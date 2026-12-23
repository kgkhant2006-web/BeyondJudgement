package game.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;

/** Backup of the save file: export, import (with checks) and an automatic copy at every start. */
public final class Backup {
    private Backup() {}

    private static final Set<String> REQUIRED = Set.of("profile", "cases", "player_progress", "player_notes");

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
            Set<String> tables = new java.util.HashSet<>();
            try (ResultSet rs = st.executeQuery("SELECT name FROM sqlite_master WHERE type='table'")) { while (rs.next()) tables.add(rs.getString(1)); }
            if (!tables.containsAll(REQUIRED)) return "This file is not a Beyond Judgement backup.";
            try (ResultSet rs = st.executeQuery("PRAGMA user_version")) {
                if (rs.next()) {
                    int v = rs.getInt(1);
                    if (v > Db.SCHEMA_VERSION) return "This backup is from a newer version of the game. Please update the game first.";
                    if (v < 2) return "This backup is from an older schema and cannot be used.";
                    // v2 (older) is accepted and migrated to the current schema on Db.init().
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
