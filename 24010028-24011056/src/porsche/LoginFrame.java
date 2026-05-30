package porsche;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField idField = new JTextField(15);
    private JPasswordField pwField = new JPasswordField(15);

    public LoginFrame() {
        setTitle("포르쉐코리아 판매관리 시스템 - 로그인");
        setSize(520, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10,10));
        main.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel title = new JLabel("포르쉐코리아 수입차 판매 DB 시스템", SwingConstants.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 20));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2,2,8,8));
        form.add(new JLabel("아이디"));
        form.add(idField);
        form.add(new JLabel("비밀번호"));
        form.add(pwField);
        main.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(3,2,8,8));
        JButton loginBtn = new JButton("직접 로그인");
        loginBtn.addActionListener(e -> login(idField.getText(), new String(pwField.getPassword())));
        buttons.add(loginBtn);

        JButton admin = new JButton("관리자 admin/****");
        admin.addActionListener(e -> login("admin","1234"));
        buttons.add(admin);

        JButton s1 = new JButton("세일즈맨 sales1/****");
        s1.addActionListener(e -> login("sales1","1234"));
        buttons.add(s1);

        JButton s2 = new JButton("세일즈맨 sales2/****");
        s2.addActionListener(e -> login("sales2","1234"));
        buttons.add(s2);

        JButton s3 = new JButton("세일즈맨 sales3/****");
        s3.addActionListener(e -> login("sales3","1234"));
        buttons.add(s3);

        main.add(buttons, BorderLayout.SOUTH);
        add(main);
    }

    private void login(String loginId, String password) {
        String sql = "SELECT * FROM USER_ACCOUNT WHERE login_id=? AND password=?";
        try (Connection conn = DBUtil.getRootConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loginId);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Session.userId = rs.getInt("user_id");
                Session.loginId = rs.getString("login_id");
                Session.name = rs.getString("name");
                Session.role = rs.getString("role");
                dispose();
                new MainFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "로그인 실패: 아이디 또는 비밀번호를 확인하세요.");
            }
        } catch (SQLException ex) {
            if ("admin".equals(loginId) && "1234".equals(password)) {
                Session.userId = 1;
                Session.loginId = "admin";
                Session.name = "관리자";
                Session.role = "ADMIN";
                dispose();
                new MainFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "DB 접속 오류입니다.\nDBTEST 생성 후 관리자 admin/****로 접속하여 첫 번째 메뉴 데이터베이스 초기화를 실행하세요.\n" + ex.getMessage());
            }
        }
    }
}
