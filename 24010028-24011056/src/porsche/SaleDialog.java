package porsche;

import javax.swing.*;
import java.sql.*;

public class SaleDialog extends BaseFormDialog {
    private JTextField vehicleId, customerId, saleDate, salePrice, payment, discount;

    public SaleDialog(JFrame owner) {
        super(owner, "본인 고객 차량 판매 등록");
        vehicleId = addField("차량번호(vehicle_id)", "25");
        customerId = addField("고객번호(customer_id)", String.valueOf(Session.userId - 1));
        saleDate = addField("판매일(YYYY-MM-DD)", "2026-05-20");
        salePrice = addField("판매가격", "130000000");
        payment = addField("결제방식", "카드");
        discount = addField("할인금액", "0");
    }

    protected void saveAction() throws Exception {
        validateInput();
        try (Connection conn = DBUtil.getSalesmanConnection()) {
            conn.setAutoCommit(false);
            try {
                // 본인 고객인지 확인
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM CUSTOMER WHERE customer_id=? AND salesman_id=?")) {
                    ps.setInt(1, Integer.parseInt(customerId.getText()));
                    ps.setInt(2, Session.userId);
                    ResultSet rs = ps.executeQuery();
                    rs.next();
                    if (rs.getInt(1) == 0) throw new SQLException("본인 담당 고객에게만 판매 등록할 수 있습니다.");
                }

                // 판매 가능 차량인지 확인
                try (PreparedStatement ps = conn.prepareStatement("SELECT status FROM VEHICLE WHERE vehicle_id=?")) {
                    ps.setInt(1, Integer.parseInt(vehicleId.getText()));
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) throw new SQLException("존재하지 않는 차량입니다.");
                    if (!"AVAILABLE".equals(rs.getString(1))) throw new SQLException("이미 판매된 차량은 다시 판매할 수 없습니다.");
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO SALE(vehicle_id,customer_id,salesman_id,sale_date,sale_price,payment_method,discount_amount) VALUES(?,?,?,?,?,?,?)")) {
                    ps.setInt(1, Integer.parseInt(vehicleId.getText()));
                    ps.setInt(2, Integer.parseInt(customerId.getText()));
                    ps.setInt(3, Session.userId);
                    ps.setString(4, saleDate.getText());
                    ps.setInt(5, Integer.parseInt(salePrice.getText()));
                    ps.setString(6, payment.getText());
                    ps.setInt(7, Integer.parseInt(discount.getText()));
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE VEHICLE SET status='SOLD' WHERE vehicle_id=?")) {
                    ps.setInt(1, Integer.parseInt(vehicleId.getText()));
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    protected String getSampleText() {
        return "샘플: vehicle_id=25, 본인 customer_id=" + (Session.userId - 1) + " 입력 → 판매 등록 후 차량 상태 자동 SOLD";
    }

    private void validateInput() throws SQLException {
        parseInt(vehicleId.getText(), "차량번호");
        parseInt(customerId.getText(), "고객번호");
        if (payment.getText().trim().isEmpty()) throw new SQLException("결제방식은 반드시 입력해야 합니다.");
        try {
            Date.valueOf(saleDate.getText().trim());
        } catch (IllegalArgumentException e) {
            throw new SQLException("판매일은 YYYY-MM-DD 형식으로 입력해야 합니다.");
        }
        int price = parseInt(salePrice.getText(), "판매가격");
        int discountAmount = parseInt(discount.getText(), "할인금액");
        if (price <= 0) throw new SQLException("판매가격은 0보다 커야 합니다.");
        if (discountAmount < 0) throw new SQLException("할인금액은 0 이상이어야 합니다.");
        if (discountAmount > price) {
            throw new SQLException("할인금액은 판매가격보다 클 수 없습니다.");
        }
    }

    private int parseInt(String value, String label) throws SQLException {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new SQLException(label + "은 숫자로 입력해야 합니다.");
        }
    }
}
