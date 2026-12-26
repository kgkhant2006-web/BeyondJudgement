package game.engine;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.Backup;
import game.db.Db;
import game.db.SaveStore;
import game.engine.progression.CaseUnlockSystem;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Headless DB/progression checks: fresh schema, saved completions, replay, sequential unlocks, legacy migration and backup validation. */
public final class ProgressionSystemTest {
    private static int checks;
    private static final List<String> failures = new ArrayList<>();

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) { failures.add(msg); System.out.println("  FAIL: " + msg); }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Path.of(System.getProperty("java.io.tmpdir"), "bj_prog_test_" + System.nanoTime());
        Files.createDirectories(dir);
        System.setProperty("bj.data", dir.toString());
        try {
            freshRunAndReplay();
            legacyMigration();
            backupChecks(dir.resolve("backup_export.db"));
            v5Migration();
        } finally {
            try { Files.deleteIfExists(dir.resolve("beyond_judgement.db")); } catch (Exception ignored) { }
            try { Files.deleteIfExists(dir.resolve("backup_export.db")); } catch (Exception ignored) { }
            try (var s = Files.list(dir)) { for (Path p : s.toList()) Files.deleteIfExists(p); } catch (Exception ignored) { }
            try (var s = Files.list(dir.resolve("backup"))) { for (Path p : s.toList()) Files.deleteIfExists(p); } catch (Exception ignored) { }
            try { Files.deleteIfExists(dir.resolve("backup")); } catch (Exception ignored) { }
            try { Files.deleteIfExists(dir); } catch (Exception ignored) { }
        }
        if (!failures.isEmpty()) {
            for (String f : failures) System.err.println("FAIL: " + f);
            throw new AssertionError(failures.size() + " progression check(s) failed");
        }
        System.out.println("ALL PROGRESSION CHECKS PASSED: " + checks + " checks");
    }

    private static Story loadStory(CaseDefinition def) throws Exception {
        try (InputStream in = ProgressionSystemTest.class.getResourceAsStream(def.file)) {
            return Story.load(in);
        }
    }

    private static void freshRunAndReplay() throws Exception {
        check(Db.init(), "fresh Db.init succeeds: " + Db.lastError());
        check(dbVersion() == Db.SCHEMA_VERSION, "fresh schema version is " + Db.SCHEMA_VERSION);
        check("".equals(SaveStore.getAvatar(Db.PROFILE)), "fresh profile avatar defaults to empty");
        check(count("cases") == 12, "12 cases seeded, got " + count("cases"));
        Set<String> expectedTables = Set.of("profile", "cases", "clues", "player_progress", "player_clues", "player_notes",
                "career_case_records", "career_stats", "career_achievements");
        check(tableNames().equals(expectedTables), "fresh save has the 6 base + 3 career tables, got " + tableNames());
        check(!tableExists("achievements") && !tableExists("player_achievements")
                        && !tableExists("case_achievements") && !tableExists("player_case_achievements"),
                "obsolete achievement tables are not created");
        check(!tableExists("player_case_records") && !tableExists("player_career") && !tableExists("career_xp_events"),
                "obsolete career/scoring tables are not created");

        CaseDefinition c1 = CaseRegistry.get().byId("case1");
        CaseDefinition c2 = CaseRegistry.get().byId("case2");
        CaseDefinition c3 = CaseRegistry.get().byId("case3");
        CaseDefinition c4 = CaseRegistry.get().byId("case4");
        check(c1 != null && c2 != null && c3 != null && c4 != null, "cases 1-4 are registered");
        check(CaseUnlockSystem.isUnlocked(c1, Set.of()), "case1 open on a fresh save");
        check(CaseUnlockSystem.isUnlocked(c2, Set.of()), "case2 open on a fresh save (same Rookie rank)");
        check(CaseUnlockSystem.state(c3, Set.of()).comingSoon() && !CaseUnlockSystem.state(c3, Set.of()).locked(),
                "case3 is coming soon on a fresh save (same Rookie rank)");
        check(CaseUnlockSystem.state(c4, Set.of()).locked(), "case4 locked until Detective rank");

        Story story = loadStory(c1);
        GameState st = new GameState();
        st.scene = story.start;
        st.playSeconds = 60;
        st.inventory.addAll(story.items.keySet());
        for (String n : story.notes.keySet()) st.notes.put(n, false);
        int pid = Db.PROFILE;
        SaveStore.complete(pid, "case1", st.toJson());
        SaveStore.clues(pid, "case1", st.inventory, st.notes.keySet());

        check(SaveStore.solvedCases(pid).equals(Set.of("case1")), "case1 marked completed");
        SaveStore.Progress done = SaveStore.load(pid, "case1");
        check(done.completed && !done.hasSave(), "completed case is closed and not resumable");
        check(SaveStore.caseDone(pid, "case1"), "caseDone reports case1 closed");

        // Rank rule: Rookie opens cases 1-3 together; Detective opens 4-6 together.
        var c2State = CaseUnlockSystem.state(c2, SaveStore.solvedCases(pid));
        check(c2State.open() && !c2State.locked() && !c2State.comingSoon(), "case2 stays playable after case1 (same rank)");
        check(CaseUnlockSystem.state(c3, SaveStore.solvedCases(pid)).comingSoon(), "case3 is coming soon during Rookie rank");

        // Replay: completion stays, hints/progress in the save are preserved, no extra rows or scores.
        GameState replay = new GameState();
        replay.scene = story.start;
        replay.recordHintOpen();
        check(replay.hintsUsed == 0, "opening the hint menu does not count as a hint");
        replay.recordHintActivation();
        replay.hintProgress.put("scene_entrance", 1);
        SaveStore.complete(pid, "case1", replay.toJson());
        SaveStore.clear(pid, "case1");
        check(SaveStore.load(pid, "case1").completed, "replay/clear keeps case1 completed");
        check(SaveStore.solvedCases(pid).size() == 1, "replay does not duplicate completion");
        GameState loadedReplay = GameState.fromJson(replay.toJson());
        check(loadedReplay.hintsUsed == 1 && Integer.valueOf(1).equals(loadedReplay.hintProgress.get("scene_entrance")),
                "hint counters/progress survive save round trip");

        SaveStore.complete(pid, "case2", st.toJson());
        check(SaveStore.solvedCases(pid).containsAll(Set.of("case1", "case2")), "case1 and case2 completed");
        var c3State = CaseUnlockSystem.state(c3, SaveStore.solvedCases(pid));
        check(!c3State.locked() && c3State.comingSoon() && !c3State.open(), "case3 is coming soon once case2 is closed");
        var c4State = CaseUnlockSystem.state(c4, SaveStore.solvedCases(pid));
        check(!c4State.locked() && c4State.open() && !c4State.comingSoon(),
                "case4 opens after case1 and case2 (empty case3 counts as already closed)");
        check(CaseUnlockSystem.effectiveCompleted(c4, SaveStore.solvedCases(pid)) == 3,
                "empty case3 fills the Rookie gap for unlock tiers");
        check(CaseUnlockSystem.state(CaseRegistry.get().byId("case5"), SaveStore.solvedCases(pid)).comingSoon(),
                "unreleased case5 is coming soon once Detective tier is reached");

        SaveStore.complete(pid, "case4", st.toJson());
        check(SaveStore.solvedCases(pid).size() == 3, "case1, case2 and case4 completed");
        var c5State = CaseUnlockSystem.state(CaseRegistry.get().byId("case5"), SaveStore.solvedCases(pid));
        check(!c5State.locked() && c5State.comingSoon() && !c5State.open(), "case5 is coming soon after case4 is closed");
    }

    private static void legacyMigration() throws Exception {
        // Replace the save with a hand-built legacy schema-3 database (old career/achievement tables and data).
        try { Files.deleteIfExists(Db.dbFile()); } catch (Exception ignored) { }
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + Db.dbFile().toAbsolutePath());
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE profile(profile_id INTEGER PRIMARY KEY, name TEXT NOT NULL DEFAULT '', settings_json TEXT)");
            st.executeUpdate("CREATE TABLE cases(case_id INTEGER PRIMARY KEY, code TEXT NOT NULL UNIQUE, title TEXT NOT NULL, description TEXT)");
            st.executeUpdate("CREATE TABLE clues(clue_id INTEGER PRIMARY KEY, case_id INTEGER NOT NULL, clue_type TEXT NOT NULL, code TEXT NOT NULL, name TEXT NOT NULL, description TEXT, UNIQUE(case_id, clue_type, code))");
            st.executeUpdate("CREATE TABLE player_progress(progress_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, case_id INTEGER NOT NULL, completed INTEGER NOT NULL DEFAULT 0, save_json TEXT, UNIQUE(profile_id, case_id))");
            st.executeUpdate("CREATE TABLE player_clues(player_clue_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, clue_id INTEGER NOT NULL, collected_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, UNIQUE(profile_id, clue_id))");
            st.executeUpdate("CREATE TABLE player_notes(note_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, case_id INTEGER NOT NULL, content TEXT, UNIQUE(profile_id, case_id))");
            st.executeUpdate("CREATE TABLE player_case_records(record_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, case_id INTEGER NOT NULL, attempts INTEGER NOT NULL DEFAULT 0, completions INTEGER NOT NULL DEFAULT 0, best_score INTEGER, best_grade TEXT, best_evidence_score INTEGER, best_deduction_score INTEGER, best_hint_score INTEGER, best_result_json TEXT, legacy_unscored INTEGER NOT NULL DEFAULT 0, first_completed_at TEXT, best_updated_at TEXT, UNIQUE(profile_id, case_id))");
            st.executeUpdate("CREATE TABLE player_career(profile_id INTEGER PRIMARY KEY, xp INTEGER NOT NULL DEFAULT 0, cases_solved INTEGER NOT NULL DEFAULT 0, position_code TEXT, total_completions INTEGER NOT NULL DEFAULT 0, total_hints INTEGER NOT NULL DEFAULT 0, total_wrong INTEGER NOT NULL DEFAULT 0, total_score INTEGER NOT NULL DEFAULT 0, updated_at TEXT)");
            st.executeUpdate("CREATE TABLE career_xp_events(xp_event_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, event_key TEXT NOT NULL, xp INTEGER NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, UNIQUE(profile_id, event_key))");
            st.executeUpdate("CREATE TABLE achievements(achievement_id INTEGER PRIMARY KEY, code TEXT NOT NULL UNIQUE, title TEXT NOT NULL, description TEXT NOT NULL, points INTEGER NOT NULL DEFAULT 0)");
            st.executeUpdate("CREATE TABLE player_achievements(player_achievement_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, achievement_id INTEGER NOT NULL, unlocked_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, UNIQUE(profile_id, achievement_id))");
            st.executeUpdate("INSERT INTO profile(profile_id, name, settings_json) VALUES(1,'Legacy','{\"lang\":\"en\"}')");
            st.executeUpdate("INSERT INTO cases(code,title,description) VALUES('case1','One',''),('case2','Two',''),('case3','Three','')");
            st.executeUpdate("INSERT INTO player_progress(profile_id,case_id,completed) SELECT 1,case_id,1 FROM cases WHERE code IN ('case1','case2','case3')");
            st.executeUpdate("INSERT INTO player_notes(profile_id,case_id,content) SELECT 1,case_id,'memo' FROM cases WHERE code='case1'");
            st.executeUpdate("INSERT INTO player_case_records(profile_id,case_id,attempts,completions,best_score,best_grade) SELECT 1,case_id,1,1,100,'S' FROM cases WHERE code='case1'");
            st.executeUpdate("INSERT INTO player_career(profile_id,xp,cases_solved,position_code,total_completions,total_score) VALUES(1,200,3,'detective',3,100)");
            st.executeUpdate("INSERT INTO career_xp_events(profile_id,event_key,xp) VALUES(1,'complete:case1',200)");
            st.executeUpdate("INSERT INTO achievements(code,title,description,points) VALUES('case_closed','Case Closed','',50)");
            st.executeUpdate("INSERT INTO player_achievements(profile_id,achievement_id) SELECT 1,achievement_id FROM achievements WHERE code='case_closed'");
            st.executeUpdate("PRAGMA user_version = 3");
        }
        check(Db.init(), "legacy v3 Db.init succeeds: " + Db.lastError());
        check(dbVersion() == Db.SCHEMA_VERSION, "legacy DB migrated to version " + Db.SCHEMA_VERSION);
        Set<String> solved = SaveStore.solvedCases(1);
        check(solved.containsAll(Set.of("case1", "case2", "case3")), "legacy completions preserved");
        check("Legacy".equals(SaveStore.getName(1)), "legacy profile name preserved");
        check("".equals(SaveStore.getAvatar(1)), "legacy profile gets empty default avatar");
        SaveStore.setAvatar(1, "assets/achievement/ranks/detective_avatar.png");
        check("assets/achievement/ranks/detective_avatar.png".equals(SaveStore.getAvatar(1)), "avatar save round-trips");
        check(SaveStore.getSettings(1) != null && SaveStore.getSettings(1).contains("lang"), "legacy settings preserved");
        check("memo".equals(SaveStore.getMemo(1, "case1")), "legacy note preserved");
        check(count("player_career") == 1 && count("player_case_records") == 1 && count("career_xp_events") == 1,
                "stale legacy career tables are left untouched");
        var migratedCareer = game.engine.career.CareerStore.loadCaseRecords(1);
        check(migratedCareer.size() == 3, "legacy completions are backfilled as career records, got " + migratedCareer.size());
        boolean allLegacy = migratedCareer.values().stream().allMatch(r -> r.legacyUnscored && r.grade == null && r.bestScore < 0);
        check(allLegacy, "legacy career records are unscored (no invented scores/grades)");
        check(game.engine.career.CareerStore.loadUnlocked(1).containsKey("first_case_closed"),
                "legacy completed save unlocks First Case Closed");
        check(game.engine.career.Rank.forCompleted(migratedCareer.size()) == game.engine.career.Rank.DETECTIVE,
                "three legacy completed cases place the detective at Detective rank");
        check(CaseUnlockSystem.isUnlocked(CaseRegistry.get().byId("case1"), solved)
                        && CaseUnlockSystem.state(CaseRegistry.get().byId("case4"), solved).open(),
                "legacy completions open case4 once the first rank tier is closed");
    }

    private static void backupChecks(Path export) throws Exception {
        Backup.exportTo(export);
        check(Backup.check(export) == null, "exported backup passes validation: " + Backup.check(export));
        // Legacy v2 file is accepted by Backup.check.
        Path v2 = Db.dataDir().resolve("v2_check.db");
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + v2.toAbsolutePath());
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE profile(profile_id INTEGER PRIMARY KEY, name TEXT NOT NULL DEFAULT '', settings_json TEXT)");
            st.executeUpdate("CREATE TABLE cases(case_id INTEGER PRIMARY KEY, code TEXT NOT NULL UNIQUE, title TEXT NOT NULL, description TEXT)");
            st.executeUpdate("CREATE TABLE player_progress(progress_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, case_id INTEGER NOT NULL, completed INTEGER NOT NULL DEFAULT 0, save_json TEXT, UNIQUE(profile_id, case_id))");
            st.executeUpdate("CREATE TABLE player_notes(note_id INTEGER PRIMARY KEY, profile_id INTEGER NOT NULL, case_id INTEGER NOT NULL, content TEXT, UNIQUE(profile_id, case_id))");
            st.executeUpdate("PRAGMA user_version = 2");
        }
        check(Backup.check(v2) == null, "v2 backup accepted for migration: " + Backup.check(v2));
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + v2.toAbsolutePath());
             Statement st = c.createStatement()) {
            st.executeUpdate("PRAGMA user_version = 99");
        }
        check(Backup.check(v2) != null, "newer backup version rejected");
    }

    /** A schema v5 save (no profile.avatar column) upgrades in place and keeps the name/settings. */
    private static void v5Migration() throws Exception {
        try { Files.deleteIfExists(Db.dbFile()); } catch (Exception ignored) { }
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + Db.dbFile().toAbsolutePath());
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE profile(profile_id INTEGER PRIMARY KEY, name TEXT NOT NULL DEFAULT '', settings_json TEXT)");
            st.executeUpdate("INSERT INTO profile(profile_id, name, settings_json) VALUES(1,'V5 Detective','{\"lang\":\"en\"}')");
            st.executeUpdate("PRAGMA user_version = 5");
        }
        check(Db.init(), "v5 Db.init succeeds: " + Db.lastError());
        check(dbVersion() == Db.SCHEMA_VERSION, "v5 save migrated to version " + Db.SCHEMA_VERSION);
        check("V5 Detective".equals(SaveStore.getName(1)), "v5 profile name preserved");
        check(SaveStore.getSettings(1) != null && SaveStore.getSettings(1).contains("lang"), "v5 settings preserved");
        check("".equals(SaveStore.getAvatar(1)), "v5 profile gets empty default avatar");
        SaveStore.setAvatar(1, "custom:avatar_1.png");
        check("custom:avatar_1.png".equals(SaveStore.getAvatar(1)), "v5 profile avatar column accepts values");
    }

    private static int dbVersion() throws Exception {
        try (Connection c = Db.conn(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    private static int count(String table) throws Exception {
        try (Connection c = Db.conn(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    private static boolean tableExists(String table) throws Exception {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?")) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static Set<String> tableNames() throws Exception {
        Set<String> out = new HashSet<>();
        try (Connection c = Db.conn(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'")) {
            while (rs.next()) out.add(rs.getString(1));
        }
        return out;
    }
}
