package porsche;

import javax.swing.*;
import java.sql.*;

public class ImportDialog extends BaseFormDialog {
    private boolean update;
    private JTextField importId, modelId, importDate, importCountry, importPrice, arrivalPort, managerId;

    public ImportDialog(JFrame owner, boolean update) {
        super(owner, update ? "차량 수입 내역 수정" : "차량 수입 내역 추가");
        this.update = update;
        if (update) importId = addField("수입번호(import_id)", "1");
        modelId = addField("모델번호(model_id)", "1");
        importDate = addField("수입일(YYYY-MM-DD)", "2026-05-01");
        importCountry = addField("수입국가", "Germany");
        importPrice = addField("수입가격", "120000000");
        arrivalPort = addField("입항항구", "부산항");
        managerId = addField("관리자번호(manager_id)", "1");
    }

    protected void saveAction() throws SQLException {
        validateInput();
        checkReferences();

        if (update) {
            int n = SqlRunner.update("UPDATE IMPORT_HISTORY SET model_id=?, import_date=?, import_country=?, import_price=?, arrival_port=?, manager_id=? WHERE import_id=?",
                    Integer.parseInt(modelId.getText()), importDate.getText(), importCountry.getText(), Integer.parseInt(importPrice.getText()),
                    arrivalPort.getText(), Integer.parseInt(managerId.getText()), Integer.parseInt(importId.getText()));
            if (n == 0) throw new SQLException("수정할 수입 내역이 존재하지 않습니다.");
        } else {
            SqlRunner.update("INSERT INTO IMPORT_HISTORY(model_id,import_date,import_country,import_price,arrival_port,manager_id) VALUES(?,?,?,?,?,?)",
                    Integer.parseInt(modelId.getText()), importDate.getText(), importCountry.getText(), Integer.parseInt(importPrice.getText()),
                    arrivalPort.getText(), Integer.parseInt(managerId.getText()));
        }
    }

    protected String getSampleText() {
        return "샘플: model_id=1, 수입일=2026-05-01, 국가=Germany, 가격=120000000, 항구=부산항, 관리자=1";
    }

    private void validateInput() throws SQLException {
        if (update) parseInt(importId.getText(), "수입번호");
        parseInt(modelId.getText(), "모델번호");
        parseInt(managerId.getText(), "관리자번호");
        if (importCountry.getText().trim().isEmpty()) throw new SQLException("수입국가는 반드시 입력해야 합니다.");
        if (arrivalPort.getText().trim().isEmpty()) throw new SQLException("입항항구는 반드시 입력해야 합니다.");
        try {
            Date.valueOf(importDate.getText().trim());
        } catch (IllegalArgumentException e) {
            throw new SQLException("수입일은 YYYY-MM-DD 형식으로 입력해야 합니다.");
        }
        if (parseInt(importPrice.getText(), "수입가격") <= 0) throw new SQLException("수입가격은 0보다 커야 합니다.");
    }

    private void checkReferences() throws SQLException {
        int mid = parseInt(modelId.getText(), "모델번호");
        int manager = parseInt(managerId.getText(), "관리자번호");
        try (Connection conn = DBUtil.getConnectionByRole(Session.role)) {
            if (!exists(conn, "SELECT COUNT(*) FROM CAR_MODEL WHERE model_id=?", mid)) {
                throw new SQLException("존재하지 않는 모델번호입니다.");
            }
            if (!exists(conn, "SELECT COUNT(*) FROM USER_ACCOUNT WHERE user_id=? AND role='ADMIN'", manager)) {
                throw new SQLException("관리자번호는 존재하는 ADMIN 계정이어야 합니다.");
            }
        }
    }

    private boolean exists(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private int parseInt(String value, String label) throws SQLException {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new SQLException(label + "는 숫자로 입력해야 합니다.");
        }
    }
}
