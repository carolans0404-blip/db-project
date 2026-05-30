package porsche;

import javax.swing.*;
import java.sql.*;

public class VehicleDialog extends BaseFormDialog {
    private boolean update;
    private JTextField vehicleId, importId, modelId, vin, color, year, mileage, status, regDate;

    public VehicleDialog(JFrame owner, boolean update) {
        super(owner, update ? "개별 차량 수정" : "개별 차량 판매가능 추가");
        this.update = update;
        if (update) vehicleId = addField("차량번호(vehicle_id)", "25");
        importId = addField("수입번호(import_id)", "46");
        modelId = addField("모델번호(model_id)", "1");
        vin = addField("VIN", "WP0ZZZ99ZTS999999");
        color = addField("색상", "Black");
        year = addField("생산연도", "2026");
        mileage = addField("주행거리", "0");
        status = addField("상태(AVAILABLE/SOLD)", "AVAILABLE");
        regDate = addField("등록일(YYYY-MM-DD)", "2026-05-10");
    }

    protected void saveAction() throws SQLException {
        validateInput();
        checkReferencesAndDuplicates();

        if (!"AVAILABLE".equals(status.getText()) && !"SOLD".equals(status.getText())) {
            throw new SQLException("상태는 AVAILABLE 또는 SOLD만 가능합니다.");
        }
        if (update) {
            int n = SqlRunner.update("UPDATE VEHICLE SET import_id=?, model_id=?, vin=?, color=?, production_year=?, mileage=?, status=?, registered_date=? WHERE vehicle_id=?",
                    Integer.parseInt(importId.getText()), Integer.parseInt(modelId.getText()), vin.getText(), color.getText(),
                    Integer.parseInt(year.getText()), Integer.parseInt(mileage.getText()), status.getText(), regDate.getText(), Integer.parseInt(vehicleId.getText()));
            if (n == 0) throw new SQLException("수정할 차량이 존재하지 않습니다.");
        } else {
            SqlRunner.update("INSERT INTO VEHICLE(import_id,model_id,vin,color,production_year,mileage,status,registered_date) VALUES(?,?,?,?,?,?,?,?)",
                    Integer.parseInt(importId.getText()), Integer.parseInt(modelId.getText()), vin.getText(), color.getText(),
                    Integer.parseInt(year.getText()), Integer.parseInt(mileage.getText()), status.getText(), regDate.getText());
        }
    }

    protected String getSampleText() {
        return "샘플: import_id=46, model_id=1, VIN=WP0ZZZ99ZTS999999, 상태=AVAILABLE";
    }

    private void validateInput() throws SQLException {
        if (vin.getText().trim().isEmpty()) throw new SQLException("VIN은 반드시 입력해야 합니다.");
        if (color.getText().trim().isEmpty()) throw new SQLException("색상은 반드시 입력해야 합니다.");
        if (!"AVAILABLE".equals(status.getText().trim()) && !"SOLD".equals(status.getText().trim())) {
            throw new SQLException("상태는 AVAILABLE 또는 SOLD만 가능합니다.");
        }
        try {
            Date.valueOf(regDate.getText().trim());
        } catch (IllegalArgumentException e) {
            throw new SQLException("등록일은 YYYY-MM-DD 형식으로 입력해야 합니다.");
        }
        int productionYear = parseInt(year.getText(), "생산연도");
        if (productionYear < 2015 || productionYear > 2030) throw new SQLException("생산연도는 2015년부터 2030년까지 입력할 수 있습니다.");
        if (parseInt(mileage.getText(), "주행거리") < 0) throw new SQLException("주행거리는 0 이상이어야 합니다.");
    }

    private void checkReferencesAndDuplicates() throws SQLException {
        int iid = parseInt(importId.getText(), "수입번호");
        int mid = parseInt(modelId.getText(), "모델번호");
        int currentVehicleId = update ? parseInt(vehicleId.getText(), "차량번호") : -1;
        try (Connection conn = DBUtil.getConnectionByRole(Session.role)) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT model_id FROM IMPORT_HISTORY WHERE import_id=?")) {
                ps.setInt(1, iid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("존재하지 않는 수입번호입니다.");
                    if (rs.getInt("model_id") != mid) throw new SQLException("수입번호의 모델번호와 입력한 모델번호가 일치해야 합니다.");
                }
            }
            checkNoOtherVehicle(conn, "SELECT vehicle_id FROM VEHICLE WHERE import_id=?", iid, currentVehicleId, "이미 판매용 차량으로 등록된 수입번호입니다.");
            checkNoOtherVehicle(conn, "SELECT vehicle_id FROM VEHICLE WHERE vin=?", vin.getText().trim(), currentVehicleId, "이미 등록된 VIN입니다.");
        }
    }

    private void checkNoOtherVehicle(Connection conn, String sql, Object value, int currentVehicleId, String message) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (rs.getInt("vehicle_id") != currentVehicleId) throw new SQLException(message);
                }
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
