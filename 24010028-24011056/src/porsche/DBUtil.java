package porsche;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {

    // 관리자 계정 접속: root / 1234
    public static Connection getRootConnection() {
        Connection conn = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // MySQL 드라이버 로드
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/DBTEST", "root","1234"); // JDBC 연결
            System.out.println("DB 연결 완료");
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC 드라이버 로드 오류");
        } catch (SQLException e) {
            System.out.println("DB 연결 오류");
        }

        return conn;
    }

    // 세일즈맨 계정 접속: user1 / 1234
    public static Connection getSalesmanConnection() {
        Connection conn = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // MySQL 드라이버 로드
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/DBTEST", "user1","1234"); // JDBC 연결
            System.out.println("DB 연결 완료");
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC 드라이버 로드 오류");
        } catch (SQLException e) {
            System.out.println("DB 연결 오류");
        }

        return conn;
    }

    // 로그인한 역할에 따라 DB 접속 계정 선택
    public static Connection getConnectionByRole(String role) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return getRootConnection();
        }
        return getSalesmanConnection();
    }
}