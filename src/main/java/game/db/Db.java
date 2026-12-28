package game.db;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.engine.Story;

import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * The local SQLite save file. Nothing to install and no login: the file is created on the first start
 * (tables come from /db/schema.sql) and lives in the user's app-data folder, so updating the game never touches it.
 * Windows: %APPDATA%\BeyondJudgement   Others: ~/.beyond_judgement   (override with -Dbj.data=folder)
 */
public final class Db {
    /** The one local profile. Kept as an id so a cloud/online version can add more profiles later. */
    public static final int PROFILE = 1;
    /** Bump when the tables change; saved in the file (PRAGMA user_version). */
    public static final int SCHEMA_VERSION = 8;

    private static Path dir, file;
    private static boolean ready = false;
    private static String lastError = "";

    private Db() {}

    public static boolean isReady() { return ready; }
    public static String lastError() { return lastError; }
    public static Path dataDir() { return dir; }
    public static Path dbFile() { return file; }

    private static void locate() {
        if (dir != null) return;
        String custom = System.getProperty("bj.data");
        if (custom != null && !custom.isBlank()) dir = Paths.get(custom);
        else {
            String appData = System.getenv("APPDATA");
            dir = appData != null && !appData.isBlank() ? Paths.get(appData, "BeyondJudgement")
                                                       : Paths.get(System.getProperty("user.home"), ".beyond_judgement");
        }
        file = dir.resolve("beyond_judgement.db");
    }

    public static synchronized boolean init() {
        ready = false;
        lastError = "";
        try {
            locate();
            Files.createDirectories(dir);
            Class.forName("org.sqlite.JDBC");
            retireOldFile();                                       // only a save from the old text-key tables (schema 1) is put aside
            if (!Files.exists(file)) Files.deleteIfExists(dir.resolve("career_fallback.json")); // brand new save: drop any stale mirror
            if (Files.exists(file)) Backup.auto();                 // keep the last two good copies before we touch it
            try (Connection c = conn(); Statement st = c.createStatement()) {
                for (String sql : schemaStatements()) st.executeUpdate(sql);
                seedCases(c);
                migrate(c);
            }
            ready = true;
        } catch (Throwable t) {
            lastError = t.getMessage() == null ? t.toString() : t.getMessage();
            System.err.println("[DB] " + lastError);
        }
        return ready;
    }

    /**
     * Delete the whole local save: the database, the automatic backups, the career mirror and uploaded avatars.
     * The caller must call init() afterwards to build a brand new save. Returns an error text, or null on success.
     */
    public static String wipeAll() {
        locate();
        try {
            ready = false;
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir.resolve("career_fallback.json"));
            Files.deleteIfExists(dir.resolve("import.tmp"));
            deleteTree(dir.resolve("backup"));
            deleteTree(dir.resolve("profile"));
            return null;
        } catch (Exception e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }

    /** Deletes a folder and everything inside it; a missing path is ignored. */
    private static void deleteTree(Path root) throws IOException {
        if (root == null || !Files.exists(root)) return;
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
        }
    }

    /**
     * Saves made before the integer keys (schema 1) cannot be read by the new tables. That file is moved to
     * backup/old_schema_v1.db (nothing is deleted) and the game starts with a clean save.
     * Older saves (schema 2 and newer) are migrated in place to the current schema.
     */
    private static void retireOldFile() throws java.io.IOException {
        if (!Files.exists(file)) return;
        int v;
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath()); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            v = rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { return; }
        if (v <= 0 || v >= 2) return;                              // 2 and newer are handled by migrate()
        Path backupDir = dir.resolve("backup");
        Files.createDirectories(backupDir);
        Files.move(file, backupDir.resolve("old_schema_v" + v + ".db"), StandardCopyOption.REPLACE_EXISTING);
    }

    public static Connection conn() throws SQLException {
        locate();
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath());
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 4000");
        }
        return c;
    }

    public static void log(Exception e) { System.err.println("[DB] " + e.getMessage()); }

    /** /db/schema.sql split into single statements (comment lines are dropped). */
    static List<String> schemaStatements() throws java.io.IOException {
        try (InputStream in = Db.class.getResourceAsStream("/db/schema.sql")) {
            if (in == null) throw new java.io.IOException("db/schema.sql is missing");
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder();
            for (String line : text.split("\\R")) if (!line.trim().startsWith("--")) sb.append(line).append('\n');
            ArrayList<String> out = new ArrayList<>();
            for (String s : sb.toString().split(";")) if (!s.isBlank()) out.add(s.trim());
            return out;
        }
    }

    // ------------------------------------------------------------------ migration
    private static int userVersion(Connection c) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Schema 2/3/4/5/6/7 -> 8: current tables are already created by schema.sql. Saved case completions live in
     * player_progress, so they are copied once into career_case_records as legacy (unscored) completions:
     * they still count toward the detective's rank, but never invent a score or grade. Obsolete tables in
     * older save files are left untouched and ignored. Schema 6 adds the profile avatar column. Schema 7
     * adds wrong-round/scoring-version columns to career_case_records with safe defaults for older saves.
     * Schema 8 adds the profile age confirmation flag. The ALTERs are guarded because a fresh save already
     * got the columns from schema.sql. Only the schema version marker is updated by this method.
     */
    private static void migrate(Connection c) throws SQLException {
        int v = userVersion(c);
        if (v > SCHEMA_VERSION) throw new SQLException("Save file is from a newer game version (" + v + ")");
        if (v == SCHEMA_VERSION) return;
        boolean auto = c.getAutoCommit();
        c.setAutoCommit(false);
        try (Statement st = c.createStatement()) {
            if (v < 5) {
                st.executeUpdate(
                        "INSERT OR IGNORE INTO career_case_records(profile_id, case_id, best_score, grade, hint_score, " +
                        "deduction_score, hints_used, total_hints, correct_first_attempts, total_required_placements, " +
                        "deduction_accuracy, completions, completed_at, updated_at, legacy_unscored) " +
                        "SELECT pp.profile_id, pp.case_id, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0.0, 1, " +
                        "CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1 FROM player_progress pp WHERE pp.completed = 1");
                st.executeUpdate(
                        "INSERT OR IGNORE INTO career_stats(profile_id) SELECT profile_id FROM profile");
                st.executeUpdate(
                        "INSERT OR IGNORE INTO career_achievements(profile_id, achievement_code, unlocked_at) " +
                        "SELECT DISTINCT profile_id, 'first_case_closed', CURRENT_TIMESTAMP " +
                        "FROM career_case_records WHERE legacy_unscored = 1");
            }
            if (v < 6 && !hasColumn(c, "profile", "avatar")) {
                st.executeUpdate("ALTER TABLE profile ADD COLUMN avatar TEXT NOT NULL DEFAULT ''");
            }
            if (v < 7) {
                addColumnIfMissing(st, c, "career_case_records", "solved_questions",
                        "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, c, "career_case_records", "total_questions",
                        "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, c, "career_case_records", "wrong_rounds",
                        "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, c, "career_case_records", "scoring_version",
                        "INTEGER NOT NULL DEFAULT 1");
            }
            if (v < 8) {
                addColumnIfMissing(st, c, "profile", "age_confirmed",
                        "INTEGER NOT NULL DEFAULT 0");
            }
            st.executeUpdate("PRAGMA user_version = " + SCHEMA_VERSION);
            c.commit();
        } catch (SQLException ex) {
            try { c.rollback(); } catch (SQLException ignored) { }
            throw ex;
        } finally {
            try { c.setAutoCommit(auto); } catch (SQLException ignored) { }
        }
    }

    private static boolean hasColumn(Connection c, String table, String column) throws SQLException {
        try (Statement cst = c.createStatement(); ResultSet rs = cst.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) if (column.equalsIgnoreCase(rs.getString("name"))) return true;
        }
        return false;
    }

    private static void addColumnIfMissing(Statement st, Connection c, String table, String column,
                                           String definition) throws SQLException {
        if (!hasColumn(c, table, column)) {
            st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    // ------------------------------------------------------------------ catalog
    /** Fill 'cases' and 'clues' from story/cases.json and the story files. Add a case = add a manifest entry. */
    private static void seedCases(Connection c) throws SQLException {
        for (CaseDefinition def : CaseRegistry.get().all()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO cases(code, title, description) VALUES(?,?,?) " +
                    "ON CONFLICT(code) DO UPDATE SET title=excluded.title, description=excluded.description")) {
                ps.setString(1, def.id);
                ps.setString(2, def.title == null ? def.label() : def.title);
                ps.setString(3, def.description);
                ps.executeUpdate();
            }
            if (def.file == null) continue;
            try (InputStream in = Db.class.getResourceAsStream(def.file)) {
                if (in == null) continue;
                Story story = Story.load(in);
                java.util.Set<String> valid = new java.util.HashSet<>();
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO clues(case_id, clue_type, code, name, description) VALUES((SELECT case_id FROM cases WHERE code=?),?,?,?,?) " +
                        "ON CONFLICT(case_id, clue_type, code) DO UPDATE SET name=excluded.name, description=excluded.description")) {
                    for (var e : story.items.entrySet()) {
                        valid.add("item\u0000" + e.getKey());
                        ps.setString(1, def.id); ps.setString(2, "item"); ps.setString(3, e.getKey());
                        ps.setString(4, localized(e.getValue().name, e.getKey()));
                        ps.setString(5, localized(e.getValue().desc, null));
                        ps.addBatch();
                    }
                    for (var e : story.notes.entrySet()) {
                        valid.add("note\u0000" + e.getKey());
                        ps.setString(1, def.id); ps.setString(2, "note"); ps.setString(3, e.getKey());
                        ps.setString(4, localized(e.getValue().text, e.getKey()));
                        ps.setString(5, e.getValue().src == null ? null : cut(e.getValue().src, 255));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                pruneStaleClues(c, def.id, valid);
            } catch (java.io.IOException ignored) { }
        }
    }

    private static final com.google.gson.Gson GSON = new com.google.gson.Gson();

    /** Snapshot of a localized Text for the catalog: {"my":...,"en":...,"ja":...} (nothing is lost for other languages). */
    private static String localized(game.engine.Text text, String fallback) {
        if (text == null) return fallback;
        return GSON.toJson(text);
    }

    /** Removes catalog rows that no longer exist in the story so old items/notes never linger in the save. */
    private static void pruneStaleClues(Connection c, String caseCode, java.util.Set<String> valid) throws SQLException {
        java.util.List<Integer> stale = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT clue_id, clue_type, code FROM clues WHERE case_id=(SELECT case_id FROM cases WHERE code=?)")) {
            ps.setString(1, caseCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (!valid.contains(rs.getString(2) + "\u0000" + rs.getString(3))) stale.add(rs.getInt(1));
                }
            }
        }
        if (stale.isEmpty()) return;
        try (PreparedStatement del = c.prepareStatement("DELETE FROM clues WHERE clue_id=?")) {
            for (int id : stale) { del.setInt(1, id); del.addBatch(); }
            del.executeBatch();
        }
    }

    private static String cut(String s, int n) { return s == null ? null : s.length() > n ? s.substring(0, n) : s; }
}
