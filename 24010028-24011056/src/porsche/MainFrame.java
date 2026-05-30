package porsche;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private JTable table = new JTable();
    private JLabel status = new JLabel(" ");
    private JPanel menuPanel = new JPanel();

    public MainFrame() {
        setTitle("포르쉐코리아 판매관리 시스템 - " + Session.name + " (" + Session.role + ")");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        menuPanel.setLayout(new GridLayout(0, 1, 4, 4));
        JScrollPane menuScroll = new JScrollPane(menuPanel);
        menuScroll.setPreferredSize(new Dimension(310, 0));

        add(menuScroll, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        if ("ADMIN".equals(Session.role)) buildAdminMenu();
        else buildSalesmanMenu();
    }

    private void addButton(String name, Runnable action) {
        JButton btn = new JButton(name);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.addActionListener(e -> {
            try { action.run(); }
            catch (Exception ex) { showError(ex); }
        });
        menuPanel.add(btn);
    }

    private void show(DefaultTableModel model, String msg) {
        table.setModel(model);
        status.setText(msg + " / 행 수: " + model.getRowCount());
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "오류: " + ex.getMessage());
    }

    private void buildAdminMenu() {
        addButton("1. 데이터베이스 초기화", () -> {
            int ok = JOptionPane.showConfirmDialog(this, "모든 테이블과 데이터를 삭제 후 샘플 데이터로 재생성합니다. 실행할까요?", "초기화", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                try {
                    DBInitializer.resetDatabase();
                    JOptionPane.showMessageDialog(this, "DB 초기화 완료");
                } catch (SQLException ex) { showError(ex); }
            }
        });

        addButton("2. 전체 테이블 보기", () -> showAllTablesDialog());
        addButton("3. 전체 차량 재고 현황", () -> runQuery(
                "SELECT status, COUNT(*) count FROM VEHICLE GROUP BY status"));
        addButton("4. 판매 가능한 차량 목록", () -> runQuery(
                "SELECT v.vehicle_id,v.vin,c.category_name,m.model_name,m.trim_name,v.color,v.production_year,m.base_price,v.status " +
                "FROM VEHICLE v JOIN CAR_MODEL m ON v.model_id=m.model_id JOIN CAR_CATEGORY c ON m.category_id=c.category_id " +
                "WHERE v.status='AVAILABLE' ORDER BY v.vehicle_id"));
        addButton("5. 전체 차량 수입 내역 조회", () -> runQuery(
                "SELECT i.import_id,m.model_name,m.trim_name,i.import_date,i.import_country,i.import_price,i.arrival_port,u.name manager " +
                "FROM IMPORT_HISTORY i JOIN CAR_MODEL m ON i.model_id=m.model_id JOIN USER_ACCOUNT u ON i.manager_id=u.user_id ORDER BY i.import_id"));
        addButton("6. 차종별 수입 금액 및 판매 통계", () -> runQuery(
                "SELECT c.category_name, COUNT(DISTINCT i.import_id) import_count, SUM(i.import_price) total_import_price, " +
                "COUNT(s.sale_id) sale_count, COALESCE(SUM(s.sale_price),0) total_sales " +
                "FROM CAR_CATEGORY c JOIN CAR_MODEL m ON c.category_id=m.category_id " +
                "LEFT JOIN IMPORT_HISTORY i ON m.model_id=i.model_id " +
                "LEFT JOIN VEHICLE v ON i.import_id=v.import_id " +
                "LEFT JOIN SALE s ON v.vehicle_id=s.vehicle_id " +
                "GROUP BY c.category_id,c.category_name"));
        addButton("7. 세일즈맨별 판매 실적 조회", () -> runQuery(
                "SELECT u.user_id,u.name,COUNT(s.sale_id) sale_count,COALESCE(SUM(s.sale_price),0) total_sales,COALESCE(AVG(s.sale_price),0) avg_sales " +
                "FROM USER_ACCOUNT u LEFT JOIN SALE s ON u.user_id=s.salesman_id WHERE u.role='SALESMAN' GROUP BY u.user_id,u.name"));
        addButton("8. 판매되지 않은 재고 차량 수량 및 내역", () -> runQuery(
                "SELECT COUNT(*) OVER() unsold_count,v.vehicle_id,v.vin,m.model_name,m.trim_name,v.color,v.production_year,m.base_price,v.registered_date " +
                "FROM VEHICLE v JOIN CAR_MODEL m ON v.model_id=m.model_id WHERE v.status='AVAILABLE' ORDER BY v.vehicle_id"));
        addButton("9. 차량 수입 내역 추가", () -> new ImportDialog(this, false).setVisible(true));
        addButton("10. 차량 수입 내역 수정", () -> new ImportDialog(this, true).setVisible(true));
        addButton("11. 개별 차량 판매가능 추가", () -> new VehicleDialog(this, false).setVisible(true));
        addButton("12. 개별 차량 수정", () -> new VehicleDialog(this, true).setVisible(true));
        addButton("13. 고객 추가", () -> new CustomerDialog(this, false, false).setVisible(true));
        addButton("14. 고객 수정", () -> new CustomerDialog(this, true, false).setVisible(true));
        addButton("15. 조건 검색", () -> new SearchDialog(this).setVisible(true));
        addButton("16. 로그아웃", this::logout);
    }

    private void buildSalesmanMenu() {
        addButton("1. 판매 가능한 차량 목록 조회", () -> runQuery(
                "SELECT v.vehicle_id,v.vin,m.model_name,m.trim_name,v.color,v.production_year,m.base_price " +
                "FROM VEHICLE v JOIN CAR_MODEL m ON v.model_id=m.model_id WHERE v.status='AVAILABLE' ORDER BY v.vehicle_id"));
        addButton("2. 가격 범위에 맞는 판매 가능 차량 조회", () -> priceRangeSearch());
        addButton("3. 내 고객 목록 조회", () -> runQuery(
                "SELECT customer_id,name,phone,email,address,birth_date,registered_date FROM CUSTOMER WHERE salesman_id=" + Session.userId));
        addButton("4. 내 전체 판매 내역 조회", () -> runQuery(
                "SELECT s.sale_id,s.sale_date,s.sale_price,s.payment_method,s.discount_amount,c.name customer,m.model_name,m.trim_name,v.vin " +
                "FROM SALE s JOIN CUSTOMER c ON s.customer_id=c.customer_id JOIN VEHICLE v ON s.vehicle_id=v.vehicle_id JOIN CAR_MODEL m ON v.model_id=m.model_id " +
                "WHERE s.salesman_id=" + Session.userId + " ORDER BY s.sale_date DESC"));
        addButton("5. 본인 고객 추가", () -> new CustomerDialog(this, false, true).setVisible(true));
        addButton("6. 본인 고객 차량 판매 등록", () -> new SaleDialog(this).setVisible(true));
        addButton("7. 본인 고객 정보 수정", () -> new CustomerDialog(this, true, true).setVisible(true));
        addButton("8. 로그아웃", this::logout);
    }

    private void runQuery(String sql) {
        try { show(SqlRunner.query(sql), "조회 완료"); }
        catch (SQLException ex) { showError(ex); }
    }

    private void showAllTablesDialog() {
        String[] tables = {"USER_ACCOUNT","CAR_CATEGORY","CAR_MODEL","IMPORT_HISTORY","VEHICLE","CUSTOMER","SALE"};
        JDialog dialog = new JDialog(this, "전체 테이블 보기", true);
        dialog.setSize(1000, 650);
        dialog.setLocationRelativeTo(this);
        JTabbedPane tabs = new JTabbedPane();
        for (String t : tables) {
            JTable jt = new JTable();
            try {
                jt.setModel(SqlRunner.query("SELECT * FROM " + t));
            } catch (SQLException ex) {
                jt.setModel(new DefaultTableModel(new Object[][]{{ex.getMessage()}}, new Object[]{"오류"}));
            }
            tabs.addTab(t, new JScrollPane(jt));
        }
        dialog.add(tabs);
        dialog.setVisible(true);
    }

    private void priceRangeSearch() {
        JTextField min = new JTextField("90000000");
        JTextField max = new JTextField("150000000");
        JPanel p = new JPanel(new GridLayout(2,2));
        p.add(new JLabel("최소 가격")); p.add(min);
        p.add(new JLabel("최대 가격")); p.add(max);
        int ok = JOptionPane.showConfirmDialog(this, p, "가격 범위 조회", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                int minPrice = parsePrice(min.getText(), "최소 가격");
                int maxPrice = parsePrice(max.getText(), "최대 가격");
                if (minPrice < 0 || maxPrice < 0) throw new SQLException("가격은 0 이상이어야 합니다.");
                if (minPrice > maxPrice) throw new SQLException("최소 가격은 최대 가격보다 클 수 없습니다.");
                show(SqlRunner.query(
                    "SELECT v.vehicle_id,v.vin,m.model_name,m.trim_name,m.base_price,v.color,v.production_year " +
                    "FROM VEHICLE v JOIN CAR_MODEL m ON v.model_id=m.model_id " +
                    "WHERE v.status='AVAILABLE' AND m.base_price BETWEEN ? AND ? ORDER BY m.base_price",
                    minPrice, maxPrice), "가격 범위 조회 완료");
            } catch (Exception ex) { showError(ex); }
        }
    }

    private int parsePrice(String value, String label) throws SQLException {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new SQLException(label + "은 숫자로 입력해야 합니다.");
        }
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}
