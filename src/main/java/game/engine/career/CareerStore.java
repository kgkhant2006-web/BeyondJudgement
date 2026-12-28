package game.engine.career;

import game.db.Db;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistence for the achievement / career dashboard.
 *
 * Primary storage is SQLite (tables career_case_records, career_stats, career_achievements in schema v5).
 * Every successful write is mirrored into a JSON fallback file in the save folder (career_fallback.json).
 * If the database cannot be read or written, the JSON snapshot is used instead, so unlocked badges and
 * career records are never silently lost. On reads the fallback is reconciled with the database: missing
 * or newer fallback rows are merged in, so a temporarily unavailable database does not discard progress.
 */
public final class CareerStore {
    private CareerStore() {}

    private static final String FALLBACK_FILE = "career_fallback.json";
    private static final Object FALLBACK_LOCK = new Object();

    // ---------------------------------------------------------------- row models
    private static final class FallbackState {
        Map<String, CaseRecord> records = new LinkedHashMap<>();
        CareerStats stats;
        Map<String, String> achievements = new LinkedHashMap<>();

        void normalize() {
            if (records == null) records = new LinkedHashMap<>();
            if (achievements == null) achievements = new LinkedHashMap<>();
        }
    }

    // ---------------------------------------------------------------- case records
    public static Map<String, CaseRecord> loadCaseRecords(int pid) {
        Map<String, CaseRecord> out = new LinkedHashMap<>();
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT c.code, r.best_score, r.grade, r.hint_score, r.deduction_score, r.hints_used, r.total_hints, " +
                     "r.correct_first_attempts, r.total_required_placements, r.deduction_accuracy, r.completions, " +
                     "r.completed_at, r.updated_at, r.legacy_unscored, " +
                     "r.solved_questions, r.total_questions, r.wrong_rounds, r.scoring_version " +
                     "FROM career_case_records r JOIN cases c ON c.case_id = r.case_id WHERE r.profile_id = ?")) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CaseRecord r = new CaseRecord();
                    r.caseId = rs.getString(1);
                    int score = rs.getInt(2);
                    r.bestScore = rs.wasNull() ? -1 : score;
                    r.grade = rs.getString(3);
                    r.hintScore = rs.getDouble(4);
                    r.deductionScore = rs.getDouble(5);
                    r.hintsUsed = rs.getInt(6);
                    r.totalHints = rs.getInt(7);
                    r.correctFirstAttempts = rs.getInt(8);
                    r.totalRequiredPlacements = rs.getInt(9);
                    r.deductionAccuracy = rs.getDouble(10);
                    r.completions = Math.max(1, rs.getInt(11));
                    r.completedAt = rs.getString(12);
                    r.updatedAt = rs.getString(13);
                    r.legacyUnscored = rs.getInt(14) != 0;
                    r.solvedQuestions = Math.max(0, rs.getInt(15));
                    r.totalQuestions = Math.max(0, rs.getInt(16));
                    r.wrongRounds = Math.max(0, rs.getInt(17));
                    int version = rs.getInt(18);
                    r.scoringVersion = version <= 0 ? 1 : version;
                    if (r.caseId != null && !r.caseId.isBlank()) out.put(r.caseId, r);
                }
            }
        } catch (SQLException e) {
            Db.log(e);
            FallbackState fb = readFallback();
            Map<String, CaseRecord> fallback = new LinkedHashMap<>();
            if (fb != null) for (Map.Entry<String, CaseRecord> en : fb.records.entrySet()) {
                if (en.getKey() != null && en.getValue() != null) fallback.put(en.getKey(), en.getValue().copy());
            }
            return fallback;
        }
        // Reconcile with the JSON mirror: add rows a failed database write left only in the fallback,
        // and prefer whichever copy was updated most recently for rows present in both places.
        FallbackState fb = readFallback();
        if (fb != null) {
            for (Map.Entry<String, CaseRecord> en : fb.records.entrySet()) {
                String key = en.getKey();
                CaseRecord fallback = en.getValue();
                if (key == null || fallback == null) continue;
                CaseRecord dbRow = out.get(key);
                if (dbRow == null || isNewer(fallback.updatedAt, dbRow.updatedAt)) {
                    out.put(key, fallback.copy());
                }
            }
        }
        return out;
    }

    public static void saveCaseRecord(int pid, String caseId, CaseRecord r) {
        if (caseId == null || caseId.isBlank() || r == null) return;
        try (Connection c = Db.conn()) {
            Integer caseDbId = caseDbId(c, caseId);
            if (caseDbId == null) return;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO career_case_records(profile_id, case_id, best_score, grade, hint_score, deduction_score, " +
                    "hints_used, total_hints, correct_first_attempts, total_required_placements, deduction_accuracy, " +
                    "completions, completed_at, updated_at, legacy_unscored, solved_questions, total_questions, " +
                    "wrong_rounds, scoring_version) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) " +
                    "ON CONFLICT(profile_id, case_id) DO UPDATE SET best_score=excluded.best_score, grade=excluded.grade, " +
                    "hint_score=excluded.hint_score, deduction_score=excluded.deduction_score, hints_used=excluded.hints_used, " +
                    "total_hints=excluded.total_hints, correct_first_attempts=excluded.correct_first_attempts, " +
                    "total_required_placements=excluded.total_required_placements, deduction_accuracy=excluded.deduction_accuracy, " +
                    "completions=excluded.completions, completed_at=excluded.completed_at, updated_at=excluded.updated_at, " +
                    "legacy_unscored=excluded.legacy_unscored, solved_questions=excluded.solved_questions, " +
                    "total_questions=excluded.total_questions, wrong_rounds=excluded.wrong_rounds, " +
                    "scoring_version=excluded.scoring_version")) {
                ps.setInt(1, pid);
                ps.setInt(2, caseDbId);
                if (r.legacyUnscored || r.bestScore < 0) ps.setNull(3, java.sql.Types.INTEGER); else ps.setInt(3, r.bestScore);
                ps.setString(4, r.grade);
                ps.setDouble(5, r.hintScore);
                ps.setDouble(6, r.deductionScore);
                ps.setInt(7, Math.max(0, r.hintsUsed));
                ps.setInt(8, Math.max(0, r.totalHints));
                ps.setInt(9, Math.max(0, r.correctFirstAttempts));
                ps.setInt(10, Math.max(0, r.totalRequiredPlacements));
                ps.setDouble(11, r.deductionAccuracy);
                ps.setInt(12, Math.max(1, r.completions));
                ps.setString(13, r.completedAt);
                ps.setString(14, r.updatedAt);
                ps.setInt(15, r.legacyUnscored ? 1 : 0);
                ps.setInt(16, Math.max(0, r.solvedQuestions));
                ps.setInt(17, Math.max(0, r.totalQuestions));
                ps.setInt(18, Math.max(0, r.wrongRounds));
                ps.setInt(19, r.scoringVersion <= 0 ? 1 : r.scoringVersion);
                ps.executeUpdate();
            }
            mirror(fb -> fb.records.put(caseId, r.copy()));
        } catch (SQLException e) {
            Db.log(e);
            mirror(fb -> fb.records.put(caseId, r.copy()));
        }
    }

    // ---------------------------------------------------------------- career stats
    public static CareerStats loadStats(int pid) {
        CareerStats fromDb = null;
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT flawless_boards, boards_completed, no_hint_clears, current_s_streak, best_s_streak, " +
                     "total_completions, updated_at FROM career_stats WHERE profile_id = ?")) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CareerStats s = new CareerStats();
                    s.flawlessBoards = rs.getInt(1);
                    s.boardsCompleted = rs.getInt(2);
                    s.noHintClears = rs.getInt(3);
                    s.currentSStreak = rs.getInt(4);
                    s.bestSStreak = rs.getInt(5);
                    s.totalCompletions = rs.getInt(6);
                    s.updatedAt = rs.getString(7);
                    fromDb = sanitize(s);
                }
            }
        } catch (SQLException e) {
            Db.log(e);
            FallbackState fb = readFallback();
            return fb != null && fb.stats != null ? sanitize(fb.stats.copy()) : new CareerStats();
        }
        FallbackState fb = readFallback();
        if (fb != null && fb.stats != null) {
            if (fromDb == null || isNewer(fb.stats.updatedAt, fromDb.updatedAt)) {
                return sanitize(fb.stats.copy());
            }
        }
        return fromDb == null ? new CareerStats() : fromDb;
    }

    public static void saveStats(int pid, CareerStats s) {
        CareerStats clean = sanitize(s);
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO career_stats(profile_id, flawless_boards, boards_completed, no_hint_clears, " +
                     "current_s_streak, best_s_streak, total_completions, updated_at) VALUES(?,?,?,?,?,?,?,?) " +
                     "ON CONFLICT(profile_id) DO UPDATE SET flawless_boards=excluded.flawless_boards, " +
                     "boards_completed=excluded.boards_completed, no_hint_clears=excluded.no_hint_clears, " +
                     "current_s_streak=excluded.current_s_streak, best_s_streak=excluded.best_s_streak, " +
                     "total_completions=excluded.total_completions, updated_at=excluded.updated_at")) {
            ps.setInt(1, pid);
            ps.setInt(2, clean.flawlessBoards);
            ps.setInt(3, clean.boardsCompleted);
            ps.setInt(4, clean.noHintClears);
            ps.setInt(5, clean.currentSStreak);
            ps.setInt(6, clean.bestSStreak);
            ps.setInt(7, clean.totalCompletions);
            ps.setString(8, clean.updatedAt);
            ps.executeUpdate();
            mirror(fb -> fb.stats = clean.copy());
        } catch (SQLException e) {
            Db.log(e);
            mirror(fb -> fb.stats = clean.copy());
        }
    }

    private static CareerStats sanitize(CareerStats s) {
        CareerStats out = s == null ? new CareerStats() : s;
        out.flawlessBoards = Math.max(0, out.flawlessBoards);
        out.boardsCompleted = Math.max(0, out.boardsCompleted);
        out.noHintClears = Math.max(0, out.noHintClears);
        out.currentSStreak = Math.max(0, out.currentSStreak);
        out.bestSStreak = Math.max(out.currentSStreak, out.bestSStreak);
        out.totalCompletions = Math.max(0, out.totalCompletions);
        return out;
    }

    // ---------------------------------------------------------------- achievements
    public static Map<String, String> loadUnlocked(int pid) {
        Map<String, String> out = new LinkedHashMap<>();
        boolean dbOk = true;
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT achievement_code, unlocked_at FROM career_achievements WHERE profile_id = ?")) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString(1);
                    if (code != null && !code.isBlank()) out.put(code, rs.getString(2) == null ? "" : rs.getString(2));
                }
            }
        } catch (SQLException e) {
            Db.log(e);
            dbOk = false;
        }
        FallbackState fb = readFallback();
        if (fb != null) {
            for (Map.Entry<String, String> en : fb.achievements.entrySet()) {
                if (en.getKey() == null || en.getKey().isBlank()) continue;
                String value = en.getValue() == null ? "" : en.getValue();
                if (!out.containsKey(en.getKey())) out.put(en.getKey(), value);
                else if (isNewer(value, out.get(en.getKey()))) out.put(en.getKey(), value);
            }
        }
        if (!dbOk && out.isEmpty() && fb != null) out.putAll(fb.achievements);
        return out;
    }

    /** Returns true when this call inserted the unlock (first time). */
    public static boolean unlockAchievement(int pid, String code, String unlockedAt) {
        if (code == null || code.isBlank()) return false;
        String at = unlockedAt == null || unlockedAt.isBlank() ? "" : unlockedAt;
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT OR IGNORE INTO career_achievements(profile_id, achievement_code, unlocked_at) VALUES(?,?,?)")) {
            ps.setInt(1, pid);
            ps.setString(2, code);
            ps.setString(3, at);
            boolean inserted = ps.executeUpdate() > 0;
            mirror(fb -> {
                if (!fb.achievements.containsKey(code) || fb.achievements.get(code).isBlank()) {
                    fb.achievements.put(code, at);
                }
            });
            return inserted;
        } catch (SQLException e) {
            Db.log(e);
            boolean[] inserted = {false};
            mirror(fb -> {
                if (!fb.achievements.containsKey(code)) {
                    fb.achievements.put(code, at);
                    inserted[0] = true;
                }
            });
            return inserted[0];
        }
    }

    /** All case codes marked completed in the original progress table (used for migration/backfill). */
    public static List<String> solvedCaseCodes(int pid) {
        List<String> out = new ArrayList<>();
        try (Connection c = Db.conn();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT c.code FROM player_progress pp JOIN cases c ON c.case_id = pp.case_id " +
                     "WHERE pp.profile_id = ? AND pp.completed = 1 ORDER BY c.case_id")) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getString(1));
            }
        } catch (SQLException e) {
            Db.log(e);
        }
        return out;
    }

    /** Remove the mirror file (used when the save database is recreated or replaced by a backup). */
    public static void clearFallback() {
        synchronized (FALLBACK_LOCK) {
            try {
                Path p = fallbackPath();
                if (p != null) Files.deleteIfExists(p);
            } catch (Exception ignored) { }
        }
    }

    // ---------------------------------------------------------------- helpers
    private static Integer caseDbId(Connection c, String code) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT case_id FROM cases WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    /** True when timestamp a is strictly later than b. Missing values never win. */
    private static boolean isNewer(String a, String b) {
        if (a == null || a.isBlank()) return false;
        if (b == null || b.isBlank()) return true;
        return a.compareTo(b) > 0;
    }

    private static Path fallbackPath() {
        return Db.dataDir() == null ? null : Db.dataDir().resolve(FALLBACK_FILE);
    }

    private static FallbackState readFallback() {
        synchronized (FALLBACK_LOCK) {
            try {
                Path p = fallbackPath();
                if (p == null || !Files.isRegularFile(p)) return null;
                String json = Files.readString(p, StandardCharsets.UTF_8);
                FallbackState fb = new com.google.gson.Gson().fromJson(json, FallbackState.class);
                if (fb == null) return null;
                fb.normalize();
                return fb;
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private static void mirror(java.util.function.Consumer<FallbackState> change) {
        synchronized (FALLBACK_LOCK) {
            try {
                Path p = fallbackPath();
                if (p == null) return;
                FallbackState fb = null;
                if (Files.isRegularFile(p)) {
                    try {
                        fb = new com.google.gson.Gson().fromJson(Files.readString(p, StandardCharsets.UTF_8), FallbackState.class);
                    } catch (Exception ignored) { }
                }
                if (fb == null) fb = new FallbackState();
                fb.normalize();
                change.accept(fb);
                if (p.getParent() != null) Files.createDirectories(p.getParent());
                String json = new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(fb);
                Files.writeString(p, json, StandardCharsets.UTF_8);
            } catch (Exception ignored) { }
        }
    }
}
