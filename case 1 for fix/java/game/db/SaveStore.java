package game.db;

import game.engine.ProfileRules;

import java.sql.*;
import java.util.*;

/** Saves, clue records, the player's own notes and settings. Every method is safe to call from a background thread. */
public final class SaveStore {
    private SaveStore() {}

    public static final class Progress {
        public boolean completed; public String saveJson;
        public boolean hasSave() { return saveJson != null && !saveJson.isBlank(); }
    }

    // One SQL text per line, so the same statements can be tested on their own.
    // The game still talks about cases and clues by their text "code" (case1, ...): the SQL turns the code into the integer key.
    static final String CASE_ID = "(SELECT case_id FROM cases WHERE code=?)";
    static final String SQL_LOAD = "SELECT completed, save_json FROM player_progress WHERE profile_id=? AND case_id=" + CASE_ID;
    static final String SQL_SAVE = "INSERT INTO player_progress(profile_id, case_id, save_json) VALUES(?," + CASE_ID + ",?) ON CONFLICT(profile_id, case_id) DO UPDATE SET save_json=excluded.save_json";
    static final String SQL_COMPLETE = "UPDATE player_progress SET completed=1, save_json=NULL WHERE profile_id=? AND case_id=" + CASE_ID;
    static final String SQL_CLEAR = "UPDATE player_progress SET save_json=NULL WHERE profile_id=? AND case_id=" + CASE_ID;
    static final String SQL_CLEAR_CLUES = "DELETE FROM player_clues WHERE profile_id=? AND clue_id IN (SELECT clue_id FROM clues WHERE case_id=" + CASE_ID + ")";
    static final String SQL_CLUE = "INSERT OR IGNORE INTO player_clues(profile_id, clue_id) SELECT ?, clue_id FROM clues WHERE case_id=" + CASE_ID + " AND clue_type=? AND code=?";
    static final String SQL_GET_MEMO = "SELECT content FROM player_notes WHERE profile_id=? AND case_id=" + CASE_ID;
    static final String SQL_SET_MEMO = "INSERT INTO player_notes(profile_id, case_id, content) VALUES(?," + CASE_ID + ",?) ON CONFLICT(profile_id, case_id) DO UPDATE SET content=excluded.content";
    static final String SQL_GET_SETTINGS = "SELECT settings_json FROM profile WHERE profile_id=?";
    static final String SQL_SET_SETTINGS = "UPDATE profile SET settings_json=? WHERE profile_id=?";
    static final String SQL_SOLVED_OTHER = "SELECT COUNT(*) FROM player_progress pp JOIN cases c ON c.case_id=pp.case_id WHERE pp.profile_id=? AND pp.completed=1 AND c.code<>?";
    static final String SQL_SOLVED_ALL = "SELECT c.code FROM player_progress pp JOIN cases c ON c.case_id=pp.case_id WHERE pp.profile_id=? AND pp.completed=1";
    static final String SQL_GET_NAME = "SELECT name FROM profile WHERE profile_id=?";
    static final String SQL_SET_NAME = "UPDATE profile SET name=? WHERE profile_id=?";
    static final String SQL_GET_AVATAR = "SELECT avatar FROM profile WHERE profile_id=?";
    static final String SQL_SET_AVATAR = "UPDATE profile SET avatar=? WHERE profile_id=?";
    static final String SQL_GET_AGE_CONFIRMED = "SELECT age_confirmed FROM profile WHERE profile_id=?";
    static final String SQL_SET_AGE_CONFIRMED = "UPDATE profile SET age_confirmed=? WHERE profile_id=?";

    public static Progress load(int pid, String caseId) {
        Progress p = new Progress();
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_LOAD)) {
            ps.setInt(1, pid); ps.setString(2, caseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { p.completed = rs.getInt(1) != 0; p.saveJson = rs.getString(2); }
            }
        } catch (SQLException e) { Db.log(e); }
        return p;
    }

    /** How many cases (other than caseId) this player has already solved. */
    public static int casesSolvedExcept(int pid, String caseId) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SOLVED_OTHER)) {
            ps.setInt(1, pid); ps.setString(2, caseId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { Db.log(e); }
        return 0;
    }

    /** Ids of every solved case. */
    public static Set<String> solvedCases(int pid) {
        Set<String> out = new HashSet<>();
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SOLVED_ALL)) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(rs.getString(1)); }
        } catch (SQLException e) { Db.log(e); }
        return out;
    }

    /** The detective's name, or "" when the player has not chosen one yet. */
    public static String getName(int pid) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_GET_NAME)) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null) return ProfileRules.cleanName(rs.getString(1));
            }
        } catch (SQLException e) { Db.log(e); }
        return "";
    }

    /** Saves a valid, normalised detective name. Invalid or unsafe text is ignored. */
    public static void setName(int pid, String name) {
        if (!ProfileRules.isValidName(name)) return;
        String safe = ProfileRules.cleanName(name);
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SET_NAME)) {
            ps.setString(1, safe); ps.setInt(2, pid); ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    /** The chosen avatar value: "" follows the rank portrait, a default asset path, or "custom:file". */
    public static String getAvatar(int pid) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_GET_AVATAR)) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next() && rs.getString(1) != null) return rs.getString(1); }
        } catch (SQLException e) { Db.log(e); }
        return "";
    }

    public static void setAvatar(int pid, String avatar) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SET_AVATAR)) {
            ps.setString(1, avatar == null ? "" : avatar); ps.setInt(2, pid); ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    /** Whether this profile has confirmed that the player is old enough to play (13+). */
    public static boolean isAgeConfirmed(int pid) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_GET_AGE_CONFIRMED)) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) != 0; }
        } catch (SQLException e) { Db.log(e); }
        return false;
    }

    public static void setAgeConfirmed(int pid, boolean confirmed) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SET_AGE_CONFIRMED)) {
            ps.setInt(1, confirmed ? 1 : 0); ps.setInt(2, pid); ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    public static boolean caseDone(int pid, String caseId) { return load(pid, caseId).completed; }

    /** The play time is part of the save JSON (GameState.playSeconds), so it needs no column of its own. */
    public static void save(int pid, String caseId, String json) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SAVE)) {
            ps.setInt(1, pid); ps.setString(2, caseId); ps.setString(3, json);
            ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    public static void complete(int pid, String caseId, String json) {
        save(pid, caseId, json);
        // the finished run is over: no save to continue from, so "Play again" starts fresh and a finished case can never be resumed
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_COMPLETE)) {
            ps.setInt(1, pid); ps.setString(2, caseId); ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    /** Start over: the save is cleared (clue records of that case too), completion is kept. */
    public static void clear(int pid, String caseId) {
        try (Connection c = Db.conn()) {
            try (PreparedStatement ps = c.prepareStatement(SQL_CLEAR)) { ps.setInt(1, pid); ps.setString(2, caseId); ps.executeUpdate(); }
            try (PreparedStatement ps = c.prepareStatement(SQL_CLEAR_CLUES)) { ps.setInt(1, pid); ps.setString(2, caseId); ps.executeUpdate(); }
        } catch (SQLException e) { Db.log(e); }
    }

    /** Remember which items / notebook entries the player has found. */
    public static void clues(int pid, String caseId, Collection<String> items, Collection<String> notes) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_CLUE)) {
            for (String i : items) { ps.setInt(1, pid); ps.setString(2, caseId); ps.setString(3, "item"); ps.setString(4, i); ps.addBatch(); }
            for (String n : notes) { ps.setInt(1, pid); ps.setString(2, caseId); ps.setString(3, "note"); ps.setString(4, n); ps.addBatch(); }
            ps.executeBatch();
        } catch (SQLException e) { Db.log(e); }
    }

    public static String getMemo(int pid, String caseId) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_GET_MEMO)) {
            ps.setInt(1, pid); ps.setString(2, caseId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next() && rs.getString(1) != null) return rs.getString(1); }
        } catch (SQLException e) { Db.log(e); }
        return "";
    }

    public static void setMemo(int pid, String caseId, String text) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SET_MEMO)) {
            ps.setInt(1, pid); ps.setString(2, caseId); ps.setString(3, text); ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    public static String getSettings(int pid) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_GET_SETTINGS)) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getString(1); }
        } catch (SQLException e) { Db.log(e); }
        return null;
    }

    public static void setSettings(int pid, String json) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_SET_SETTINGS)) {
            ps.setString(1, json); ps.setInt(2, pid); ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }
}
