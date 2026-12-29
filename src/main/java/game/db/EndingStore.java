package game.db;

import game.engine.history.CaseEndingRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the case_ending_history table. Safe to call from a background thread. */
public final class EndingStore {
    private EndingStore() {}

    // one row per playthrough: reaching the end of the same run again updates it instead of adding a copy
    private static final String SQL_ADD = "INSERT INTO case_ending_history(profile_id, case_id, run_key, ending_id, ending_title, ending_type, completed, completed_at) "
            + "VALUES(?,(SELECT case_id FROM cases WHERE code=?),?,?,?,?,?,CURRENT_TIMESTAMP) "
            + "ON CONFLICT(profile_id, case_id, run_key) DO UPDATE SET ending_id=excluded.ending_id, ending_title=excluded.ending_title, "
            + "ending_type=excluded.ending_type, completed=excluded.completed";
    private static final String SQL_ALL = "SELECT c.code, c.title, h.ending_id, h.ending_title, h.ending_type, h.completed, "
            + "strftime('%Y-%m-%d %H:%M', h.completed_at, 'localtime') FROM case_ending_history h JOIN cases c ON c.case_id=h.case_id "
            + "WHERE h.profile_id=? ORDER BY h.ending_record_id DESC";

    public static void add(int pid, String caseId, String runKey, String endingId, String title, String type, boolean completed) {
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_ADD)) {
            ps.setInt(1, pid); ps.setString(2, caseId); ps.setString(3, runKey);
            ps.setString(4, endingId); ps.setString(5, title); ps.setString(6, type); ps.setInt(7, completed ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) { Db.log(e); }
    }

    /** Every record of this player, newest first. */
    public static List<CaseEndingRecord> all(int pid) {
        List<CaseEndingRecord> out = new ArrayList<>();
        try (Connection c = Db.conn(); PreparedStatement ps = c.prepareStatement(SQL_ALL)) {
            ps.setInt(1, pid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new CaseEndingRecord(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getInt(6) != 0, rs.getString(7)));
            }
        } catch (SQLException e) { Db.log(e); }
        return out;
    }
}
