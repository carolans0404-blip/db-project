package porsche;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class SearchDialog extends JDialog {
    private JComboBox<String> type = new JComboBox<>(new String[]{"차량 모델명","차량 상태","고객명","세일즈맨명","판매일"});
    private JTextField keyword = new JTextField(20);
    private JTable result = new JTable();

    public SearchDialog(JFrame owner) {
        super(owner, "조건 검색", true);
        setSize(850, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel();
        top.add(new JLabel("검색 조건"));
        top.add(type);
        top.add(new JLabel("검색어"));
        top.add(keyword);
        JButton search = new JButton("검색");
        top.add(search);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(result), BorderLayout.CENTER);

        search.addActionListener(e -> doSearch());
    }

    private void doSearch() {
        String k = "%" + keyword.getText() + "%";
        String sql;
        Object param = k;
        switch ((String) type.getSelectedItem()) {
            case "차량 모델명":
                sql = "SELECT v.vehicle_id,v.vin,m.model_name,m.trim_name,v.status FROM VEHICLE v JOIN CAR_MODEL m ON v.model_id=m.model_id WHERE m.model_name LIKE ?";
                break;
            case "차량 상태":
                sql = "SELECT * FROM VEHICLE WHERE status LIKE ?";
                break;
            case "고객명":
                sql = "SELECT * FROM CUSTOMER WHERE name LIKE ?";
                break;
            case "세일즈맨명":
                sql = "SELECT s.sale_id,u.name salesman,c.name customer,s.sale_price,s.sale_date FROM SALE s JOIN USER_ACCOUNT u ON s.salesman_id=u.user_id JOIN CUSTOMER c ON s.customer_id=c.customer_id WHERE u.name LIKE ?";
                break;
            default:
                sql = "SELECT * FROM SALE WHERE sale_date LIKE ?";
                break;
        }
        try {
            result.setModel(SqlRunner.query(sql, param));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "검색 오류: " + ex.getMessage());
        }
    }
}
