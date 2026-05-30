package porsche;

import java.sql.*;
import java.time.LocalDate;
import java.util.Random;

public class DBInitializer {
    public static void resetDatabase() throws SQLException {
        try (Connection conn = DBUtil.getRootConnection()) {
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                st.execute("SET FOREIGN_KEY_CHECKS=0");
                st.execute("DROP TABLE IF EXISTS SALE");
                st.execute("DROP TABLE IF EXISTS VEHICLE");
                st.execute("DROP TABLE IF EXISTS CUSTOMER");
                st.execute("DROP TABLE IF EXISTS IMPORT_HISTORY");
                st.execute("DROP TABLE IF EXISTS CAR_MODEL");
                st.execute("DROP TABLE IF EXISTS CAR_CATEGORY");
                st.execute("DROP TABLE IF EXISTS USER_ACCOUNT");
                st.execute("SET FOREIGN_KEY_CHECKS=1");

                st.execute("CREATE TABLE USER_ACCOUNT (" +
                        "user_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "login_id VARCHAR(30) UNIQUE NOT NULL," +
                        "password VARCHAR(100) NOT NULL," +
                        "name VARCHAR(30) NOT NULL," +
                        "role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','SALESMAN'))," +
                        "phone VARCHAR(20)," +
                        "email VARCHAR(100)," +
                        "hire_date DATE)");

                st.execute("CREATE TABLE CAR_CATEGORY (" +
                        "category_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "category_name VARCHAR(30) NOT NULL," +
                        "description VARCHAR(200))");

                st.execute("CREATE TABLE CAR_MODEL (" +
                        "model_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "category_id INT NOT NULL," +
                        "model_name VARCHAR(50) NOT NULL," +
                        "trim_name VARCHAR(50) NOT NULL," +
                        "fuel_type VARCHAR(20) NOT NULL," +
                        "base_price INT NOT NULL CHECK (base_price > 0)," +
                        "engine_info VARCHAR(100)," +
                        "FOREIGN KEY(category_id) REFERENCES CAR_CATEGORY(category_id))");

                st.execute("CREATE TABLE IMPORT_HISTORY (" +
                        "import_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "model_id INT NOT NULL," +
                        "import_date DATE NOT NULL," +
                        "import_country VARCHAR(50) NOT NULL," +
                        "import_price INT NOT NULL CHECK (import_price > 0)," +
                        "arrival_port VARCHAR(50)," +
                        "manager_id INT NOT NULL," +
                        "FOREIGN KEY(model_id) REFERENCES CAR_MODEL(model_id)," +
                        "FOREIGN KEY(manager_id) REFERENCES USER_ACCOUNT(user_id))");

                st.execute("CREATE TABLE VEHICLE (" +
                        "vehicle_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "import_id INT UNIQUE NOT NULL," +
                        "model_id INT NOT NULL," +
                        "vin VARCHAR(50) UNIQUE NOT NULL," +
                        "color VARCHAR(30) NOT NULL," +
                        "production_year INT NOT NULL CHECK (production_year BETWEEN 2015 AND 2030)," +
                        "mileage INT DEFAULT 0 CHECK (mileage >= 0)," +
                        "status VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE','SOLD'))," +
                        "registered_date DATE NOT NULL," +
                        "FOREIGN KEY(import_id) REFERENCES IMPORT_HISTORY(import_id)," +
                        "FOREIGN KEY(model_id) REFERENCES CAR_MODEL(model_id))");

                st.execute("CREATE TABLE CUSTOMER (" +
                        "customer_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "salesman_id INT NOT NULL," +
                        "name VARCHAR(30) NOT NULL," +
                        "phone VARCHAR(20) UNIQUE NOT NULL," +
                        "email VARCHAR(100)," +
                        "address VARCHAR(200)," +
                        "birth_date DATE," +
                        "registered_date DATE NOT NULL," +
                        "FOREIGN KEY(salesman_id) REFERENCES USER_ACCOUNT(user_id))");

                st.execute("CREATE TABLE SALE (" +
                        "sale_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "vehicle_id INT UNIQUE NOT NULL," +
                        "customer_id INT NOT NULL," +
                        "salesman_id INT NOT NULL," +
                        "sale_date DATE NOT NULL," +
                        "sale_price INT NOT NULL CHECK (sale_price > 0)," +
                        "payment_method VARCHAR(30) NOT NULL," +
                        "discount_amount INT DEFAULT 0 CHECK (discount_amount >= 0)," +
                        "FOREIGN KEY(vehicle_id) REFERENCES VEHICLE(vehicle_id)," +
                        "FOREIGN KEY(customer_id) REFERENCES CUSTOMER(customer_id)," +
                        "FOREIGN KEY(salesman_id) REFERENCES USER_ACCOUNT(user_id))");
            }

            insertSampleData(conn);
            createMysqlUsersAndPrivileges(conn);
            conn.commit();
        }
    }

    private static void insertSampleData(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO USER_ACCOUNT(login_id,password,name,role,phone,email,hire_date) VALUES(?,?,?,?,?,?,?)")) {
            Object[][] users = {
                    {"admin","1234","관리자","ADMIN","010-0000-0000","admin@porsche.co.kr","2020-01-01"},
                    {"sales1","1234","김민준","SALESMAN","010-1111-1111","sales1@porsche.co.kr","2022-03-01"},
                    {"sales2","1234","이서연","SALESMAN","010-2222-2222","sales2@porsche.co.kr","2022-06-01"},
                    {"sales3","1234","박지훈","SALESMAN","010-3333-3333","sales3@porsche.co.kr","2023-01-10"}
            };
            for (Object[] u : users) {
                for (int i=0;i<u.length;i++) ps.setObject(i+1,u[i]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO CAR_CATEGORY(category_name,description) VALUES(?,?)")) {
            Object[][] cats = {
                    {"스포츠카","911, 718, Cayman 계열"},
                    {"세단","Panamera 계열"},
                    {"SUV","Macan, Cayenne 계열"},
                    {"전기차","Taycan, Macan Electric 계열"}
            };
            for (Object[] c: cats) { ps.setObject(1,c[0]); ps.setObject(2,c[1]); ps.addBatch(); }
            ps.executeBatch();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO CAR_MODEL(category_id,model_name,trim_name,fuel_type,base_price,engine_info) VALUES(?,?,?,?,?,?)")) {
            Object[][] models = {
                    {1,"911","Carrera","Gasoline",171100000,"3.0L Twin-Turbo Flat-6"},
                    {1,"911","Turbo S","Gasoline",309900000,"3.7L Twin-Turbo Flat-6"},
                    {1,"718 Boxster","Style Edition","Gasoline",103500000,"2.0L Turbo Flat-4"},
                    {1,"718 Boxster","GTS 4.0","Gasoline",132000000,"4.0L Flat-6"},
                    {1,"718 Cayman","S","Gasoline",108000000,"2.5L Turbo Flat-4"},
                    {1,"718 Cayman","GT4 RS","Gasoline",185000000,"4.0L Flat-6"},
                    {2,"Panamera","4","Gasoline",176700000,"2.9L V6"},
                    {2,"Panamera","Turbo E-Hybrid","Hybrid",299000000,"4.0L V8 Hybrid"},
                    {3,"Macan","Base","Gasoline",89900000,"2.0L Turbo I4"},
                    {3,"Macan","GTS","Gasoline",127000000,"2.9L V6"},
                    {3,"Cayenne","Base","Gasoline",133100000,"3.0L V6"},
                    {3,"Cayenne","E-Hybrid","Hybrid",145000000,"3.0L V6 Hybrid"},
                    {4,"Taycan","Base","Electric",129900000,"Single Motor"},
                    {4,"Taycan","Turbo","Electric",209800000,"Dual Motor"},
                    {4,"Macan Electric","4","Electric",99100000,"Dual Motor"},
                    {4,"Macan Electric","Turbo","Electric",138500000,"Dual Motor"}
            };
            for (Object[] m: models) {
                for (int i=0;i<m.length;i++) ps.setObject(i+1,m[i]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        Random r = new Random(7);
        String[] countries = {"Germany","Finland","Slovakia"};
        String[] ports = {"부산항","인천항","평택항"};
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO IMPORT_HISTORY(model_id,import_date,import_country,import_price,arrival_port,manager_id) VALUES(?,?,?,?,?,?)")) {
            for (int i=1; i<=50; i++) {
                int modelId = ((i-1) % 16) + 1;
                ps.setInt(1, modelId);
                ps.setDate(2, Date.valueOf(LocalDate.of(2026,1,1).plusDays(i)));
                ps.setString(3, countries[i % countries.length]);
                ps.setInt(4, 70000000 + modelId * 3500000 + r.nextInt(12000000));
                ps.setString(5, ports[i % ports.length]);
                ps.setInt(6, 1);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        String[] colors = {"Black","White","Silver","Red","Blue","Gray"};
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO VEHICLE(import_id,model_id,vin,color,production_year,mileage,status,registered_date) VALUES(?,?,?,?,?,?,?,?)")) {
            for (int i=1; i<=45; i++) {
                int modelId = ((i-1) % 16) + 1;
                ps.setInt(1, i);
                ps.setInt(2, modelId);
                ps.setString(3, String.format("WP0ZZZ99ZTS%06d", i));
                ps.setString(4, colors[i % colors.length]);
                ps.setInt(5, 2025 + (i % 2));
                ps.setInt(6, r.nextInt(300));
                ps.setString(7, i <= 20 ? "SOLD" : "AVAILABLE");
                ps.setDate(8, Date.valueOf(LocalDate.of(2026,2,1).plusDays(i)));
                ps.addBatch();
            }
            ps.executeBatch();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO CUSTOMER(salesman_id,name,phone,email,address,birth_date,registered_date) VALUES(?,?,?,?,?,?,?)")) {
            for (int i=1; i<=12; i++) {
                int salesman = 2 + ((i-1) % 3);
                ps.setInt(1, salesman);
                ps.setString(2, "고객" + i);
                ps.setString(3, String.format("010-55%02d-%04d", i, 1000+i));
                ps.setString(4, "customer" + i + "@email.com");
                ps.setString(5, "서울시 강남구 테헤란로 " + i);
                ps.setDate(6, Date.valueOf(LocalDate.of(1980 + (i % 15), (i % 12)+1, (i % 27)+1)));
                ps.setDate(7, Date.valueOf(LocalDate.of(2026,3,1).plusDays(i)));
                ps.addBatch();
            }
            ps.executeBatch();
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO SALE(vehicle_id,customer_id,salesman_id,sale_date,sale_price,payment_method,discount_amount) VALUES(?,?,?,?,?,?,?)")) {
            for (int i=1; i<=20; i++) {
                int customer = ((i-1) % 12) + 1;
                int salesman = 2 + ((customer-1) % 3);
                ps.setInt(1, i);
                ps.setInt(2, customer);
                ps.setInt(3, salesman);
                ps.setDate(4, Date.valueOf(LocalDate.of(2026,4,1).plusDays(i)));
                ps.setInt(5, 100000000 + i * 3500000);
                ps.setString(6, (i % 3 == 0) ? "할부" : (i % 3 == 1 ? "카드" : "현금"));
                ps.setInt(7, (i % 5) * 1000000);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void createMysqlUsersAndPrivileges(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE USER IF NOT EXISTS 'user1'@'localhost' IDENTIFIED BY '1234'");
            st.execute("ALTER USER 'user1'@'localhost' IDENTIFIED BY '1234'");
            st.execute("REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'user1'@'localhost'");
            st.execute("GRANT ALL PRIVILEGES ON DBTEST.* TO 'root'@'localhost'");
            st.execute("GRANT SELECT ON DBTEST.CAR_CATEGORY TO 'user1'@'localhost'");
            st.execute("GRANT SELECT ON DBTEST.CAR_MODEL TO 'user1'@'localhost'");
            st.execute("GRANT SELECT ON DBTEST.VEHICLE TO 'user1'@'localhost'");
            st.execute("GRANT SELECT, INSERT, UPDATE ON DBTEST.CUSTOMER TO 'user1'@'localhost'");
            st.execute("GRANT SELECT, INSERT ON DBTEST.SALE TO 'user1'@'localhost'");
            st.execute("GRANT UPDATE(status) ON DBTEST.VEHICLE TO 'user1'@'localhost'");
            st.execute("FLUSH PRIVILEGES");
        } catch (SQLException e) {
            // 학교 PC 환경에 따라 CREATE USER 권한 문제가 생길 수 있으므로 메시지만 전달
            throw e;
        }
    }
}
