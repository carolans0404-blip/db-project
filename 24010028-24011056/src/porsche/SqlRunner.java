package porsche;

import java.sql.*;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

public class SqlRunner {
    public static DefaultTableModel query(String sql, Object... params) throws SQLException {
        try (Connection conn = DBUtil.getConnectionByRole(Session.role);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return toTableModel(rs);
            }
        }
    }

    public static int update(String sql, Object... params) throws SQLException {
        try (Connection conn = DBUtil.getConnectionByRole(Session.role);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    public static DefaultTableModel toTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        Vector<String> cols = new Vector<>();
        for (int i=1; i<=md.getColumnCount(); i++) cols.add(md.getColumnLabel(i));
        Vector<Vector<Object>> rows = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i=1; i<=md.getColumnCount(); i++) row.add(rs.getObject(i));
            rows.add(row);
        }
        return new DefaultTableModel(rows, cols);
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i=0; i<params.length; i++) ps.setObject(i+1, params[i]);
    }
}
