package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.Db;
import game.db.EndingStore;
import game.db.SaveStore;
import game.engine.history.CaseEndingRecord;
import game.engine.history.EndingHistory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Set;

/** Ending history: recording, replay, restart, old saves and the query used by later cases. Run with -Dbj.data=empty folder. */
public final class EndingHistoryTest {
    private static int errors, checks;
    private static void check(boolean ok, String msg) { checks++; if (!ok) { errors++; System.out.println("FAIL " + msg); } }

    private static Story story(CaseDefinition d) throws Exception {
        try (InputStream in = EndingHistoryTest.class.getResourceAsStream(d.file)) { return Story.load(in); }
    }
    private static Story.AltEnding alt(Story s, String flag) {
        GameState g = new GameState(); g.flags.add(flag);
        return s.altEnding(g);
    }
    /** What GameScreen.ending() does with the save file. */
    private static void finish(CaseDefinition d, Story.AltEnding a, GameState g) {
        boolean wrong = a != null && "wrong".equals(a.type);
        if (!wrong) SaveStore.complete(1, d.id, g.toJson());
        EndingHistory.record(1, d, a, g);
        if (wrong) SaveStore.clear(1, d.id);
    }
    private static CaseEndingRecord now(String id) { return EndingHistory.current(1, id).orElse(null); }

    public static void main(String[] args) throws Exception {
        check(Db.init(), "db init " + Db.lastError());
        CaseDefinition c4 = CaseRegistry.get().byId("case4"), c5 = CaseRegistry.get().byId("case5"), c6 = CaseRegistry.get().byId("case6");
        check(EndingStore.all(1).isEmpty() && EndingHistory.flags(1).isEmpty(), "a new save has no records");

        // an old save: case 4 closed before this feature, with its own career data and no ending table
        GameState old = new GameState();
        SaveStore.complete(1, "case4", old.toJson());
        SaveStore.save(1, "case2", "{\"scene\":\"x\",\"flags\":[\"keep\"]}");
        try (Connection c = Db.conn(); Statement st = c.createStatement()) { st.execute("DROP TABLE case_ending_history"); }
        check(Db.init(), "old save opens " + Db.lastError());
        check(SaveStore.caseDone(1, "case4") && now("case4") == null, "old completion stays, ending unknown");
        check(EndingHistory.flags(1).equals(Set.of("closed:case4")), "no ending flag is invented " + EndingHistory.flags(1));
        check(SaveStore.load(1, "case2").saveJson.contains("keep"), "other save data untouched");
        check(GameState.fromJson("{\"flags\":[]}").runId != null, "old save JSON gets a run id");

        // case 4: true ending
        Story s4 = story(c4);
        GameState run = new GameState();
        finish(c4, null, run);
        check(now("case4") != null && "true".equals(now("case4").endingType()) && "THE TRUTH REVEALED".equals(now("case4").endingTitle())
                && "The First Death".equals(now("case4").caseTitle()) && now("case4").completedAt() != null, "case 4 recorded " + now("case4"));
        finish(c4, null, GameState.fromJson(run.toJson()));
        check(EndingHistory.history(1, "case4").size() == 1, "the same run is not recorded twice");
        // replay with another ending
        finish(c4, alt(s4, "c4_incomplete"), new GameState());
        check("incomplete".equals(now("case4").endingType()) && "THE MISSING TRUTH".equals(now("case4").endingTitle()), "latest is current " + now("case4"));
        check(EndingHistory.history(1, "case4").size() == 2, "earlier ending kept");

        // case 5: incomplete, then true
        finish(c5, alt(story(c5), "c5_incomplete"), new GameState());
        check("HALF THE TRUTH".equals(now("case5").endingTitle()), "case 5 incomplete recorded");
        finish(c5, null, new GameState());
        check("true".equals(now("case5").endingType()) && EndingHistory.history(1, "case5").size() == 2, "case 5 true recorded");

        // case 6: wrong deduction first, then true, then wrong again
        Story s6 = story(c6);
        finish(c6, alt(s6, "c6_wrong"), new GameState());
        check(now("case6") == null && !SaveStore.caseDone(1, "case6") && EndingHistory.history(1, "case6").size() == 1, "wrong deduction does not close the case");
        finish(c6, null, new GameState());
        finish(c6, alt(s6, "c6_wrong"), new GameState());
        check("THE TRUTH RESTORED".equals(now("case6").endingTitle()) && SaveStore.caseDone(1, "case6"), "a later wrong try keeps the closing ending");
        finish(c6, alt(s6, "c6_incomplete"), new GameState());
        check("hidden_part".equals(now("case6").endingId()) && "THE HIDDEN PART".equals(now("case6").endingTitle()), "case 6 incomplete " + now("case6"));

        // restart
        check(Db.init(), "restart " + Db.lastError());
        check(EndingStore.all(1).size() == 8, "records survive a restart: " + EndingStore.all(1).size());

        // what a later case can read
        Set<String> f = EndingHistory.flags(1);
        check(f.contains("ending:case4:incomplete") && f.contains("ending:case5:true") && f.contains("ending_id:case6:hidden_part")
                && f.contains("closed:case6"), "flags " + f);
        GameState later = new GameState(); later.flags.addAll(f);
        check(later.eval("ending:case5:true & !ending:case4:true"), "flags work in story conditions");
        check(now("case1") == null && EndingHistory.history(1, "case1").isEmpty(), "an unplayed case is unknown");
        SaveStore.clear(1, "case6");
        check(now("case6") != null && SaveStore.load(1, "case2").saveJson.contains("keep"), "starting again keeps history and other saves");

        System.out.println(errors == 0 ? "ALL ENDING HISTORY CHECKS PASSED: " + checks + " checks" : errors + " CHECK(S) FAILED");
        System.exit(errors == 0 ? 0 : 1);
    }
}
