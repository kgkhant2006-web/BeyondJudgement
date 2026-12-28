package game.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Backup of the save file: export, import (with checks) and an automatic copy at every start. */
public final class Backup {
    private Backup() {}

    /** The core tables every historic save (v2+) has. */
    private static final Set<String> REQUIRED = Set.of("profile", "cases", "player_progress", "player_notes");

    /** Full current-schema tables and columns; a v8 backup missing any of these is incomplete or damaged. */
    private static final Map<String, Set<String>> CURRENT_SCHEMA = Map.ofEntries(
            Map.entry("profile", Set.of("profile_id", "name", "settings_json", "avatar", "age_confirmed")),
            Map.entry("cases", Set.of("case_id", "code", "title", "description")),
            Map.entry("clues", Set.of("clue_id", "case_id", "clue_type", "code", "name", "description")),
            Map.entry("player_progress", Set.of("progress_id", "profile_id", "case_id", "completed", "save_json")),
            Map.entry("player_clues", Set.of("player_clue_id", "profile_id", "clue_id", "collected_at")),
            Map.entry("player_notes", Set.of("note_id", "profile_id", "case_id", "content")),
            Map.entry("career_case_records", Set.of("record_id", "profile_id", "case_id", "best_score", "grade",
                    "hint_score", "deduction_score", "hints_used", "total_hints", "correct_first_attempts",
                    "total_required_placements", "deduction_accuracy", "completions", "completed_at", "updated_at",
                    "legacy_unscored", "solved_questions", "total_questions", "wrong_rounds", "scoring_version")),
            Map.entry("career_stats", Set.of("profile_id", "flawless_boards", "boards_completed", "no_hint_clears",
                    "current_s_streak", "best_s_streak", "total_completions", "updated_at")),
            Map.entry("career_achievements", Set.of("unlock_id", "profile_id", "achievement_code", "unlocked_at")));

    /** Write a consistent copy of the whole save to 'target' (VACUUM INTO, safe while the game runs). */
    public static void exportTo(Path target) throws SQLException, java.io.IOException {
        Files.deleteIfExists(target);
        try (Connection c = Db.conn(); Statement st = c.createStatement()) {
            st.execute("VACUUM INTO '" + target.toAbsolutePath().toString().replace("'", "''") + "'");
        }
    }

    /** Is 'file' a Beyond Judgement save from this game (or an older one)? Returns an error text, or null when it is fine. */
    public static String check(Path file) {
        if (!Files.isRegularFile(file)) return "File not found.";
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath()); Statement st = c.createStatement()) {
            Set<String> tables = new HashSet<>();
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table'")) { while (rs.next()) tables.add(rs.getString(1)); }
            if (!tables.containsAll(REQUIRED)) return "This file is not a Beyond Judgement backup.";
            int version = 0;
            try (ResultSet rs = st.executeQuery("PRAGMA user_version")) {
                if (rs.next()) {
                    version = rs.getInt(1);
                    if (version > Db.SCHEMA_VERSION) return "This backup is from a newer version of the game. Please update the game first.";
                    if (version < 2) return "This backup is from an older schema and cannot be used.";
                    // v2..current-1 (older) are accepted and migrated to the current schema on Db.init().
                }
            }
            if (version == Db.SCHEMA_VERSION) {
                if (!tables.containsAll(CURRENT_SCHEMA.keySet())) {
                    return "This backup is missing tables required by this version of the game.";
                }
                for (Map.Entry<String, Set<String>> e : CURRENT_SCHEMA.entrySet()) {
                    Set<String> columns = new HashSet<>();
                    try (ResultSet rs = st.executeQuery("PRAGMA table_info(" + e.getKey() + ")")) {
                        while (rs.next()) columns.add(rs.getString("name"));
                    }
                    if (!columns.containsAll(e.getValue())) {
                        return "This backup is missing columns required by this version of the game (" + e.getKey() + ").";
                    }
                }
            }
            try (ResultSet rs = st.executeQuery("PRAGMA integrity_check")) {
                if (rs.next() && !"ok".equalsIgnoreCase(rs.getString(1))) return "This backup file is damaged.";
            }
            return null;
        } catch (SQLException e) {
            return "This file cannot be read as a backup.";
        }
    }

    /** Replace the current save with 'source'. The current save is kept as backup/before_import.db first. Call Db.init() afterwards. */
    public static void importFrom(Path source) throws java.io.IOException, SQLException {
        Path backupDir = Db.dataDir().resolve("backup");
        Files.createDirectories(backupDir);
        if (Files.exists(Db.dbFile())) exportTo(backupDir.resolve("before_import.db"));
        Path tmp = Db.dataDir().resolve("import.tmp");
        Files.copy(source, tmp, StandardCopyOption.REPLACE_EXISTING);
        Files.move(tmp, Db.dbFile(), StandardCopyOption.REPLACE_EXISTING);
        game.engine.career.CareerStore.clearFallback();   // the imported save replaces any mirrored career snapshot
    }

    /** At every start: keep the last two copies (auto_last.db, auto_prev.db) in backup/. */
    static void auto() {
        try {
            Path backupDir = Db.dataDir().resolve("backup");
            Files.createDirectories(backupDir);
            Path last = backupDir.resolve("auto_last.db"), prev = backupDir.resolve("auto_prev.db");
            if (Files.exists(last)) Files.copy(last, prev, StandardCopyOption.REPLACE_EXISTING);
            Files.copy(Db.dbFile(), last, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[DB] auto backup failed: " + e.getMessage());
        }
    }
}
