package porsche;

import javax.swing.*;
import java.sql.*;

public class CustomerDialog extends BaseFormDialog {
    private boolean update;
    private boolean onlyMine;
    private JTextField customerId, salesmanId, name, phone, email, address, birth, regDate;

    public CustomerDialog(JFrame owner, boolean update, boolean onlyMine) {
        super(owner, update ? "고객 수정" : "고객 추가");
        this.update = update;
        this.onlyMine = onlyMine;
        if (update) customerId = addField("고객번호(customer_id)", "1");
        salesmanId = addField("담당 세일즈맨번호", onlyMine ? String.valueOf(Session.userId) : "2");
        name = addField("고객명", "홍길동");
        phone = addField("연락처", "010-9999-9999");
        email = addField("이메일", "hong@email.com");
        address = addField("주소", "서울시 강남구");
        birth = addField("생년월일(YYYY-MM-DD)", "1995-01-01");
        regDate = addField("등록일(YYYY-MM-DD)", "2026-05-10");
        if (onlyMine) salesmanId.setEditable(false);
    }

    protected void saveAction() throws SQLException {
        int sid = parseInt(salesmanId.getText(), "담당 세일즈맨번호");
        if (onlyMine && sid != Session.userId) throw new SQLException("세일즈맨은 본인 담당 고객만 등록 또는 수정할 수 있습니다.");
        validateInput();
        checkDuplicatePhone();

        if (update) {
            String sql = "UPDATE CUSTOMER SET salesman_id=?, name=?, phone=?, email=?, address=?, birth_date=?, registered_date=? WHERE customer_id=?";
            if (onlyMine) sql += " AND salesman_id=" + Session.userId;
            int n = SqlRunner.update(sql, sid, name.getText(), phone.getText(), email.getText(), address.getText(), birth.getText(), regDate.getText(), Integer.parseInt(customerId.getText()));
            if (n == 0) throw new SQLException("수정 대상이 없거나 본인 고객이 아닙니다.");
        } else {
            SqlRunner.update("INSERT INTO CUSTOMER(salesman_id,name,phone,email,address,birth_date,registered_date) VALUES(?,?,?,?,?,?,?)",
                    sid, name.getText(), phone.getText(), email.getText(), address.getText(), birth.getText(), regDate.getText());
        }
    }

    protected String getSampleText() {
        return onlyMine ? "샘플: 본인 salesman_id=" + Session.userId + " 고객만 등록/수정 가능" : "샘플: salesman_id=2, 고객명=홍길동";
    }

    private void validateInput() throws SQLException {
        parseInt(salesmanId.getText(), "담당 세일즈맨번호");
        if (update) parseInt(customerId.getText(), "고객번호");
        if (name.getText().trim().isEmpty()) throw new SQLException("고객명은 반드시 입력해야 합니다.");
        if (phone.getText().trim().isEmpty()) throw new SQLException("연락처는 반드시 입력해야 합니다.");
        try {
            Date.valueOf(birth.getText().trim());
            Date.valueOf(regDate.getText().trim());
        } catch (IllegalArgumentException e) {
            throw new SQLException("날짜는 YYYY-MM-DD 형식으로 입력해야 합니다.");
        }
    }

    private void checkDuplicatePhone() throws SQLException {
        String sql = "SELECT customer_id FROM CUSTOMER WHERE phone=?";
        try (Connection conn = DBUtil.getConnectionByRole(Session.role);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone.getText().trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int foundId = rs.getInt("customer_id");
                    if (!update || foundId != parseInt(customerId.getText(), "고객번호")) {
                        throw new SQLException("이미 등록된 연락처입니다. 같은 고객을 중복 등록할 수 없습니다.");
                    }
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
