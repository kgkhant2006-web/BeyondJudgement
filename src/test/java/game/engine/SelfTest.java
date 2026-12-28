package game.engine;

import java.io.InputStream;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Headless check of the story (no JavaFX, no database):
 *   1) every dialogue / menu / scene / item / note / image that the story mentions really exists;
 *   2) a scripted walkthrough plays the whole case from the entrance to the ending.
 * Run:  java -cp target/classes:target/test-classes:<gson.jar> game.engine.SelfTest
 */
public final class SelfTest {
    static boolean nonBlank(String s) { return s != null && !s.isBlank(); }
    static int errors = 0;
    static void check(boolean ok, String msg) { if (!ok) { errors++; System.out.println("  FAIL: " + msg); } }

    // ------------------------------------------------------------------ reference check
    static void validate(Story s) {
        Set<String> seenImgs = new TreeSet<>();
        for (Story.Scene sc : s.scenes.values()) {
            seenImgs.add(sc.bg);
            acts(s, sc.onEnter, sc.id); acts(s, sc.onFirstEnter, sc.id);
            check(sc.titles != null && nonBlank(sc.titles.my) && nonBlank(sc.titles.en) && nonBlank(sc.titles.ja),
                    "localized location titles (my/en/ja) missing for scene " + sc.id);
            for (String lang : new String[]{"my", "en", "ja"})
                check(nonBlank(sc.titleFor(lang)), "blank " + lang + " location title for scene " + sc.id);
            for (Story.Obj o : sc.objects) {
                if (o.img != null) seenImgs.add(o.img);
                acts(s, o.click, sc.id + "/" + o.id);
                if (o.drops != null) for (var e : o.drops.entrySet()) { check(s.items.containsKey(e.getKey()), "drop item " + e.getKey()); acts(s, e.getValue(), sc.id + "/" + o.id); }
                if (o.charId != null) check(s.chars.containsKey(o.charId), "char " + o.charId + " in " + sc.id);
                boolean box = o.x != null && o.y != null && o.w != null && o.h != null;
                boolean spr = o.cx != null && o.by != null && o.size != null && o.img != null;
                check(box || spr, "object has neither box nor sprite: " + sc.id + "/" + o.id);
            }
        }
        for (var m : s.menus.entrySet()) {
            for (Story.Option o : m.getValue().options) acts(s, o.acts, "menu " + m.getKey());
            acts(s, m.getValue().bye, "menu " + m.getKey());
        }
        acts(s, s.reviewActs, "reviewActs");
        for (var d : s.dialogues.entrySet()) for (List<String> l : d.getValue()) {
            check(l.size() == 4 || l.size() == 5, "dialogue line must have 4 parts: " + d.getKey());
            check("@".equals(l.get(0)) || s.chars.containsKey(l.get(0)), "unknown speaker " + l.get(0) + " in " + d.getKey());
        }
        for (Story.Item it : s.items.values()) { seenImgs.add(it.img); if (it.big != null) seenImgs.addAll(it.big); }
        for (Story.Chr c : s.chars.values()) if (c.sprite != null) seenImgs.add(c.sprite);
        for (String p : seenImgs) check(SelfTest.class.getResource("/" + p) != null, "missing resource " + p);
        System.out.println("validated: " + s.scenes.size() + " scenes, " + s.dialogues.size() + " dialogues, " + seenImgs.size() + " images");
    }

    static void acts(Story s, List<Story.Act> list, String where) {
        if (list == null) return;
        for (Story.Act a : list) {
            switch (a.op) {
                case "dialogue" -> check(s.dialogues.containsKey(a.id), where + ": dialogue " + a.id);
                case "menu" -> check(s.menus.containsKey(a.id), where + ": menu " + a.id);
                case "goto" -> check(s.scenes.containsKey(a.scene), where + ": scene " + a.scene);
                case "give", "remove", "use" -> check(s.items.containsKey(a.item), where + ": item " + a.item);
                case "note" -> check(s.notes.containsKey(a.id), where + ": note " + a.id);
                case "choice" -> { for (Story.Choice c : a.choices) acts(s, c.acts, where); }
                case "if" -> { acts(s, a.then, where); acts(s, a.otherwise, where); }
                case "puzzle" -> acts(s, a.then, where);
                case "elevator" -> check(s.scenes.containsKey(a.scene), where + ": scene " + a.scene);
                case "flag", "toast", "show", "sfx", "ending", "scare" -> { }
                default -> check(false, where + ": unknown action " + a.op);
            }
        }
    }

    // ------------------------------------------------------------------ headless Ui
    static final class TestUi implements Ui {
        final Deque<Integer> menuPicks = new ArrayDeque<>(), choicePicks = new ArrayDeque<>();
        final List<String> log = new ArrayList<>();
        boolean ended; String scene;
        /** Room-to-room changes routed through Ui.transition (the same hook GameScreen animates). */
        int transitions;
        @Override public void transition(Runnable swap, Runnable after) {
            transitions++;
            swap.run();
            if (after != null) after.run();
        }
        public void dialogue(List<Line> lines, Runnable done) { for (Line l : lines) log.add(l.speaker + ": " + l.text.get("en")); done.run(); }
        public void menu(Story.Menu m, List<Story.Option> vis, IntConsumer picked) {
            int p = menuPicks.isEmpty() ? -1 : menuPicks.poll();
            check(p < vis.size(), "menu pick " + p + " out of " + vis.size() + " in " + m.title.en());
            picked.accept(p);
        }
        public void choice(List<Story.Choice> vis, IntConsumer picked) { picked.accept(choicePicks.isEmpty() ? 0 : choicePicks.poll()); }
        public void toast(String m) { log.add("[toast] " + m); }
        public void sceneChanged(Story.Scene s) { scene = s.id; }
        public void show(List<String> imgs, Runnable done) { log.add("[show] " + imgs); done.run(); }
        public void puzzle(String id, Consumer<Boolean> r) { log.add("[puzzle] " + id); r.accept(true); }
        public void ending() { ended = true; }
        public void refresh() { }
        public void sfx(String n) { }
        public void elevator(int from, int to, String title, Runnable mid, Runnable done) {
            transitions++;                    // the elevator has its own door/ride animation instead of the fade
            mid.run(); done.run();
        }
        public void scare(String kind, Runnable done) { done.run(); }
    }

    static Story.Obj obj(Story s, String scene, String id) {
        for (Story.Obj o : s.scenes.get(scene).objects) if (o.id.equals(id)) return o;
        throw new IllegalStateException("no object " + scene + "/" + id);
    }

    static TestUi ui; static Runner r; static GameState st; static Story story;
    static void click(String scene, String id) {
        check(scene.equals(st.scene), "expected to be in " + scene + " but in " + st.scene);
        Story.Obj o = obj(story, scene, id);
        check(r.visible(o), scene + "/" + id + " should be visible");
        int before = ui.transitions;
        r.click(o); check(!r.busy() || ui.ended, "runner stuck after click " + scene + "/" + id);
        if (!scene.equals(st.scene))
            check(ui.transitions == before + 1, "room change must use one transition: " + scene + " -> " + st.scene);
        else
            check(ui.transitions == before, "in-room action must not fade/transition: " + scene + "/" + id);
    }
    static void drop(String scene, String id, String item) {
        check(scene.equals(st.scene), "expected to be in " + scene + " but in " + st.scene);
        check(st.has(item), "should own " + item);
        check(r.drop(obj(story, scene, id), item), "drop " + item + " on " + scene + "/" + id + " should work");
    }
    static void picks(Integer... p) { ui.menuPicks.addAll(Arrays.asList(p)); }
    static void hidden(String scene, String id) { check(!r.unlocked(obj(story, scene, id)), scene + "/" + id + " should still be locked"); }
    static void leaveTo(String expected) {
        check(r.leave(), "leave from " + st.scene);
        check(expected.equals(st.scene), "leave from " + st.scene + " -> " + expected + ", was " + st.scene);
    }
    static void inspect(String item) {
        check(st.has(item), "should own " + item);
        Story.Item it = story.items.get(item);
        check(it != null && it.onInspect != null, "inspectable " + item);
        if (it == null || it.onInspect == null) return;
        r.runActs(it.onInspect);
        check(!r.busy(), "runner stuck after inspect " + item);
    }

    public static void main(String[] args) throws Exception {
        try (InputStream in = SelfTest.class.getResourceAsStream("/story/case1.json")) { story = Story.load(in); }
        validate(story);

        ui = new TestUi(); st = new GameState(); r = new Runner(story, st, ui);
        r.startNewGame(); check("entrance".equals(st.scene), "start scene");
        check(st.history.isEmpty(), "no back on first scene");
        check(st.flags.contains("map_unlocked"), "entrance intro unlocks the map");

        // entrance -> 1F toilet hall; window rod
        ui.choicePicks.add(0); click("entrance", "go_inside"); check("toilet_hall".equals(st.scene), "toilet hall after entrance");
        click("toilet_hall", "window"); check("window".equals(st.scene), "toilet window");
        click("window", "rod"); check(st.has("EV_CHAIR_LEG") && st.flags.contains("chair_leg_found"), "metal rod");
        leaveTo("toilet_hall");

        // female toilet -> stalls -> wrong stall then stall 3 (crime scene)
        click("toilet_hall", "female"); check("toilet_in".equals(st.scene), "toilet_in");
        check(st.flags.contains("entered_toilet"), "entered_toilet flag");
        click("toilet_in", "stalls"); check("toilet_stalls".equals(st.scene), "stalls");
        click("toilet_stalls", "stall1"); check("toilet_empty".equals(st.scene), "wrong stall");
        leaveTo("toilet_stalls");
        click("toilet_stalls", "stall3"); check("toilet_body".equals(st.scene), "right stall");
        check(st.flags.contains("door_checked"), "stall door checked");
        click("toilet_body", "body"); check(st.has("EV_Medical_Report") && st.flags.contains("body_inspected"), "medical report");
        click("toilet_body", "trash_can"); check(st.has("EV_KNIFE") && st.flags.contains("knife_found"), "knife");
        click("toilet_body", "wall_footprints"); check(st.has("EV_FOOTPRINT") && st.hasNote("note_01") && st.flags.contains("footprint_found"), "footprint note");
        // The old drag-phone-onto-body shortcut is gone: unlocking now needs the passcode puzzle.
        check(r.drop(obj(story, "toilet_body", "body"), "EV_LOCKED_PHONE"), "locked phone drop gives guidance");
        check(!st.flags.contains("phone_unlocked") && !st.has("EV_PHONE_LOG"), "body drop no longer unlocks the phone");
        leaveTo("toilet_stalls"); leaveTo("toilet_in");

        // medical report -> police -> autopsy note; bag: key, phone, hidden photo
        drop("toilet_in", "police", "EV_Medical_Report");
        check(st.hasNote("note_02") && st.has("EV_AUTOPSY") && st.flags.contains("autopsy_received") && !st.has("EV_Medical_Report"), "autopsy result");
        click("toilet_in", "bag"); check("bag_view".equals(st.scene) && st.flags.contains("bag_found"), "victim's bag");
        check(!r.visible(obj(story, "bag_view", "empty_bag")), "empty_bag hidden before all items found");
        click("bag_view", "locker_key"); check(st.has("EV_LOCKER_KEY") && st.flags.contains("key_found"), "locker key");
        click("bag_view", "victim_phone"); check(st.has("EV_LOCKED_PHONE") && st.flags.contains("phone_found"), "locked phone");
        check(!r.visible(obj(story, "bag_view", "empty_bag")), "empty_bag still hidden before the photo");
        click("bag_view", "photo_clue"); check(st.has("EV_PHOTO") && st.flags.contains("photo_found"), "hidden photo");
        check(r.visible(obj(story, "bag_view", "empty_bag")), "empty_bag visible after key+phone+photo");
        click("bag_view", "empty_bag");
        leaveTo("toilet_in");

        // phone passcode puzzle (1204) on inspect
        inspect("EV_LOCKED_PHONE");
        check(ui.log.contains("[puzzle] phonelock"), "phone lock puzzle opened");
        check(!st.has("EV_LOCKED_PHONE") && st.has("EV_PHONE_LOG") && st.has("EV_UNKNOWN_PROFILE") && st.flags.contains("phone_unlocked"),
                "phone unlocked through the puzzle");
        leaveTo("toilet_hall"); leaveTo("hall1");

        // 1F storage: wallet + broken chair match
        click("hall1", "to_storage"); check("storeroom".equals(st.scene), "storage room");
        click("storeroom", "broken_chair"); check("storeroom_zoom".equals(st.scene), "broken chair close-up");
        click("storeroom_zoom", "wallet_on_floor"); check(st.has("EV_WALLET") && st.flags.contains("wallet_found"), "wallet");
        drop("storeroom_zoom", "broken_chair", "EV_CHAIR_LEG");
        check(st.hasNote("note_03") && st.flags.contains("chair_matched") && !st.has("EV_CHAIR_LEG"), "chair matched");
        leaveTo("storeroom"); leaveTo("hall1");

        // 2F locker room: key puzzle -> open locker -> ASCII sheet
        click("hall1", "to_hall2"); check("hall2".equals(st.scene), "hall2 via elevator");
        click("hall2", "to_lockers"); check("locker_room".equals(st.scene), "locker room");
        click("locker_room", "door"); check("locker_row".equals(st.scene), "locker row");
        drop("locker_row", "phyo_locker", "EV_LOCKER_KEY");
        check("locker_open".equals(st.scene) && st.flags.contains("locker_opened") && !st.has("EV_LOCKER_KEY"), "locker opened");
        click("locker_open", "ascii_sheet"); check(st.has("EV_ASCII_SHEET") && st.flags.contains("sheet_collected"), "ascii sheet");
        leaveTo("locker_row"); leaveTo("locker_room"); leaveTo("hall2");

        // school office: knife -> headmaster (q0, q1)
        click("hall2", "to_office"); check("office".equals(st.scene), "office");
        picks(0, 1, -1); drop("office", "headmaster", "EV_KNIFE");
        check(st.flags.contains("knife_asked_headmaster") && st.flags.contains("hm_q0_done") && st.flags.contains("hm_q1_done") && st.hasNote("note_05"),
                "headmaster knife + first questions");
        leaveTo("hall2");

        // classroom interviews (first pass)
        click("hall2", "to_classroom"); check("classroom".equals(st.scene), "classroom");
        picks(0, 1, -1); click("classroom", "aye"); check(st.flags.contains("amkp_q1_done") && st.flags.contains("amkp_q3_done") && st.hasNote("note_06"), "Aye first pass");
        picks(0, 1, -1); click("classroom", "jue"); check(st.flags.contains("jnl_q2_done") && st.has("EV_FAKE_ACC"), "Jue gives fake account");
        picks(0, 1, -1); click("classroom", "hein"); check(st.flags.contains("htz_q2_done"), "Hein first pass");
        drop("classroom", "hein", "EV_WALLET"); check(st.flags.contains("htz_wallet_shown") && st.hasNote("note_07") && !st.has("EV_WALLET"), "Hein wallet");
        picks(0, 1, -1); click("classroom", "thet"); check(st.flags.contains("tpm_q2_done") && st.hasNote("note_08"), "Thet first pass");
        picks(0, -1); click("classroom", "kaung"); check(st.asked.contains("kaung:0"), "Kaung intro asked");
        picks(0, 1, -1); click("classroom", "nang"); check(st.flags.contains("nk_q2_done") && st.hasNote("note_09"), "Nann Khin knife");

        // flip cheat sheet -> ASCII decode with phone log; match fake account
        inspect("EV_ASCII_SHEET"); check(st.flags.contains("sheet_flipped"), "cheat sheet flipped");
        check(r.dropItem("EV_ASCII_SHEET", "EV_PHONE_LOG"), "sheet + phone log combine");
        check(ui.log.contains("[puzzle] ascii"), "ascii puzzle opened");
        check(st.flags.contains("ascii_decoded") && st.hasNote("note_04") && st.has("EV_DECODED_MSG")
                && !st.has("EV_ASCII_SHEET") && !st.has("EV_PHONE_LOG"), "ascii decoded");
        check(r.dropItem("EV_UNKNOWN_PROFILE", "EV_FAKE_ACC"), "fake account matches unknown profile");
        check(st.flags.contains("fake_acc_matched") && !st.has("EV_FAKE_ACC") && !st.has("EV_UNKNOWN_PROFILE"), "fake account matched");

        // new questions unlock: Aye "Who is Panda?", Kaung q2/q3
        picks(1, -1); click("classroom", "aye"); check(st.flags.contains("amkp_q2_done"), "Aye Panda question");
        picks(1, 2, -1); click("classroom", "kaung"); check(st.flags.contains("kkk_q2_done") && st.flags.contains("kkk_q3_done"), "Kaung alibi questions");
        leaveTo("hall2");

        // 1F old classroom -> plan paper (still locked until headmaster q2)
        click("hall2", "to_hall1"); check("hall1".equals(st.scene), "hall1 via elevator");
        click("hall1", "to_disused"); check("disused_classroom".equals(st.scene), "old classroom");
        check(st.has("EV_PLAN_PAPER") && st.flags.contains("entered_disused"), "plan paper obtained");
        click("disused_classroom", "plan_paper"); check(!st.flags.contains("paper_solved"), "plan paper locked before all interviews");
        leaveTo("hall1");

        // back to the headmaster: q2 (old classroom) + extra (Kaung's alibi)
        click("hall1", "to_hall2"); check("hall2".equals(st.scene), "hall2 again");
        click("hall2", "to_office"); check("office".equals(st.scene), "office again");
        picks(2, 3, -1); click("office", "headmaster");
        check(st.flags.contains("hm_q2_done") && st.flags.contains("hm_extra_done"), "headmaster q2 + extra");
        leaveTo("hall2");

        // classroom: plan_ready notification fires on entry now that every interview is done
        click("hall2", "to_classroom"); check("classroom".equals(st.scene), "classroom again");
        check(st.flags.contains("plan_notified"), "plan ready notification fired");
        leaveTo("hall2");

        // old classroom: decode plan -> classroom, accusation intro
        click("hall2", "to_hall1"); click("hall1", "to_disused"); check("disused_classroom".equals(st.scene), "old classroom again");
        click("disused_classroom", "plan_paper"); check(ui.log.contains("[puzzle] plan"), "plan puzzle opened");
        check(st.flags.contains("paper_solved") && st.hasNote("note_10") && !st.has("EV_PLAN_PAPER"), "plan solved");
        check("classroom".equals(st.scene) && st.flags.contains("accusation_intro_done"), "back in classroom with accusation intro");
        check(st.eval("paper_solved & !accused_kkk") && ui.log.stream().noneMatch(s -> s.contains("[puzzle] timeline")), "accusations unlocked after the plan paper, timeline still locked");


        // confront all three suspects from their menus
        picks(2, -1); click("classroom", "thet"); check(st.flags.contains("accused_tpm") && !st.flags.contains("deduction_ready"), "Thet confronted");
        picks(2, -1); click("classroom", "hein"); check(st.flags.contains("accused_htz") && !st.flags.contains("deduction_ready"), "Hein confronted");
        picks(3, -1); click("classroom", "kaung"); check(st.flags.contains("accused_kkk"), "Kaung confronted");
        check(st.flags.contains("deduction_ready") && st.hasNote("note_11") && st.hasNote("note_12"), "deduction ready + NOTE_11/12");
        for (int i = 1; i <= 12; i++) check(st.hasNote(String.format("note_%02d", i)), "has note_" + String.format("%02d", i));

        // detective board -> after_deduction dialogue -> movement timeline -> ending
        click("classroom", "detective"); check(ui.log.contains("[puzzle] detective_board"), "detective board opened");
        check(ui.log.contains("[puzzle] timeline"), "timeline puzzle opened after the board");
        int boardAt = ui.log.indexOf("[puzzle] detective_board");
        int afterDeductionAt = ui.log.indexOf("detective: The board is complete. Kaung Khant Kyaw is the culprit.");
        int timelineAt = ui.log.indexOf("[puzzle] timeline");
        check(boardAt >= 0 && afterDeductionAt > boardAt && timelineAt > afterDeductionAt,
                "after_deduction dialogue runs between the board and the timeline puzzle");
        check(st.flags.contains("board_solved") && st.flags.contains("after_deduction_done") && st.flags.contains("timeline_solved")
                && st.flags.contains("case_done"), "board, after_deduction, timeline + case done");
        check(ui.ended && "ending_scene".equals(st.scene), "ending reached");
        check(r.reviewReady(), "review ready once the case is closed");
        game.content.CaseDefinition case1 = game.content.CaseRegistry.get().byId("case1");
        check(case1 != null, "case1 registered in story/cases.json");

        // rank-based case unlocks: three cases per rank, all open together
        game.content.CaseDefinition c2def = game.content.CaseRegistry.get().byId("case2");
        game.content.CaseDefinition c3def = game.content.CaseRegistry.get().byId("case3");
        game.content.CaseDefinition c4def = game.content.CaseRegistry.get().byId("case4");
        check(game.engine.progression.CaseUnlockSystem.isUnlocked(case1, Set.of()), "case1 open on a fresh save");
        check(c2def == null, "case2 removed from story/cases.json");
        game.engine.progression.CaseUnlockSystem.UnlockState c3Fresh = game.engine.progression.CaseUnlockSystem.state(c3def, Set.of());
        check(!c3Fresh.locked() && c3Fresh.comingSoon() && !c3Fresh.open(), "case3 is coming soon on a fresh save (same Rookie rank)");
        check(game.engine.progression.CaseUnlockSystem.state(c4def, Set.of()).locked(), "case4 locked below Detective rank");
        check(!game.engine.progression.CaseUnlockSystem.isUnlocked(c4def, Set.of("case1", "case2")), "case4 waits for Detective rank");
        check(game.engine.progression.CaseUnlockSystem.state(c4def, Set.of("case1", "case2", "case3")).comingSoon(),
                "case4 is coming soon once Detective rank is reached");

        // save / load round trip
        GameState copy = GameState.fromJson(st.toJson());
        check(copy.flags.equals(st.flags) && copy.inventory.equals(st.inventory) && copy.notes.equals(st.notes) && copy.history.equals(st.history), "save/load round trip");
        // resuming a save fades into the saved room through the same transition hook, without replaying entry actions
        TestUi resumeUi = new TestUi();
        Runner resumeRunner = new Runner(story, GameState.fromJson(st.toJson()), resumeUi);
        int resumeBefore = resumeUi.transitions;
        resumeRunner.resume();
        check(resumeUi.transitions == resumeBefore + 1 && st.scene.equals(resumeUi.scene),
                "resume must fade into the saved room (" + st.scene + " vs " + resumeUi.scene + ")");
        Story.Scene plain = new Story.Scene(); plain.title = "Plain";
        check("Plain".equals(plain.titleFor("my")) && "Plain".equals(plain.titleFor("ja")), "scene title falls back when no localized titles exist");
        // review must not be ready too early
        GameState fresh = new GameState(); check(!new Runner(story, fresh, new TestUi()).reviewReady(), "review not ready on a new game");
        System.out.println(errors == 0 ? "ALL CHECKS PASSED (" + ui.log.size() + " log lines)" : errors + " CHECK(S) FAILED");
        if (errors > 0) System.exit(1);
    }
}
