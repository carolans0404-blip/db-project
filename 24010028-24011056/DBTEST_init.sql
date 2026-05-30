CREATE DATABASE IF NOT EXISTS DBTEST
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE DBTEST;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS SALE;
DROP TABLE IF EXISTS VEHICLE;
DROP TABLE IF EXISTS CUSTOMER;
DROP TABLE IF EXISTS IMPORT_HISTORY;
DROP TABLE IF EXISTS CAR_MODEL;
DROP TABLE IF EXISTS CAR_CATEGORY;
DROP TABLE IF EXISTS USER_ACCOUNT;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE USER_ACCOUNT (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    login_id VARCHAR(30) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(30) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','SALESMAN')),
    phone VARCHAR(20),
    email VARCHAR(100),
    hire_date DATE
);

CREATE TABLE CAR_CATEGORY (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(30) NOT NULL,
    description VARCHAR(200)
);

CREATE TABLE CAR_MODEL (
    model_id INT PRIMARY KEY AUTO_INCREMENT,
    category_id INT NOT NULL,
    model_name VARCHAR(50) NOT NULL,
    trim_name VARCHAR(50) NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    base_price INT NOT NULL CHECK (base_price > 0),
    engine_info VARCHAR(100),
    FOREIGN KEY(category_id) REFERENCES CAR_CATEGORY(category_id)
);

CREATE TABLE IMPORT_HISTORY (
    import_id INT PRIMARY KEY AUTO_INCREMENT,
    model_id INT NOT NULL,
    import_date DATE NOT NULL,
    import_country VARCHAR(50) NOT NULL,
    import_price INT NOT NULL CHECK (import_price > 0),
    arrival_port VARCHAR(50),
    manager_id INT NOT NULL,
    FOREIGN KEY(model_id) REFERENCES CAR_MODEL(model_id),
    FOREIGN KEY(manager_id) REFERENCES USER_ACCOUNT(user_id)
);

CREATE TABLE VEHICLE (
    vehicle_id INT PRIMARY KEY AUTO_INCREMENT,
    import_id INT UNIQUE NOT NULL,
    model_id INT NOT NULL,
    vin VARCHAR(50) UNIQUE NOT NULL,
    color VARCHAR(30) NOT NULL,
    production_year INT NOT NULL CHECK (production_year BETWEEN 2015 AND 2030),
    mileage INT DEFAULT 0 CHECK (mileage >= 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE','SOLD')),
    registered_date DATE NOT NULL,
    FOREIGN KEY(import_id) REFERENCES IMPORT_HISTORY(import_id),
    FOREIGN KEY(model_id) REFERENCES CAR_MODEL(model_id)
);

CREATE TABLE CUSTOMER (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    salesman_id INT NOT NULL,
    name VARCHAR(30) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100),
    address VARCHAR(200),
    birth_date DATE,
    registered_date DATE NOT NULL,
    FOREIGN KEY(salesman_id) REFERENCES USER_ACCOUNT(user_id)
);

CREATE TABLE SALE (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    vehicle_id INT UNIQUE NOT NULL,
    customer_id INT NOT NULL,
    salesman_id INT NOT NULL,
    sale_date DATE NOT NULL,
    sale_price INT NOT NULL CHECK (sale_price > 0),
    payment_method VARCHAR(30) NOT NULL,
    discount_amount INT DEFAULT 0 CHECK (discount_amount >= 0),
    FOREIGN KEY(vehicle_id) REFERENCES VEHICLE(vehicle_id),
    FOREIGN KEY(customer_id) REFERENCES CUSTOMER(customer_id),
    FOREIGN KEY(salesman_id) REFERENCES USER_ACCOUNT(user_id)
);

INSERT INTO USER_ACCOUNT(login_id,password,name,role,phone,email,hire_date) VALUES
('admin','1234','관리자','ADMIN','010-0000-0000','admin@porsche.co.kr','2020-01-01'),
('sales1','1234','김민준','SALESMAN','010-1111-1111','sales1@porsche.co.kr','2022-03-01'),
('sales2','1234','이서연','SALESMAN','010-2222-2222','sales2@porsche.co.kr','2022-06-01'),
('sales3','1234','박지훈','SALESMAN','010-3333-3333','sales3@porsche.co.kr','2023-01-10');

INSERT INTO CAR_CATEGORY(category_name,description) VALUES
('스포츠카','911, 718 Boxster, 718 Cayman 계열'),
('세단','Panamera 계열'),
('SUV','Macan, Cayenne 계열'),
('전기차','Taycan, Macan Electric 계열');

INSERT INTO CAR_MODEL(category_id,model_name,trim_name,fuel_type,base_price,engine_info) VALUES
(1,'911','Carrera','Gasoline',171100000,'3.0L Twin-Turbo Flat-6'),
(1,'911','Turbo S','Gasoline',309900000,'3.7L Twin-Turbo Flat-6'),
(1,'718 Boxster','Style Edition','Gasoline',103500000,'2.0L Turbo Flat-4'),
(1,'718 Boxster','GTS 4.0','Gasoline',132000000,'4.0L Flat-6'),
(1,'718 Cayman','S','Gasoline',108000000,'2.5L Turbo Flat-4'),
(1,'718 Cayman','GT4 RS','Gasoline',185000000,'4.0L Flat-6'),
(2,'Panamera','4','Gasoline',176700000,'2.9L V6'),
(2,'Panamera','Turbo E-Hybrid','Hybrid',299000000,'4.0L V8 Hybrid'),
(3,'Macan','Base','Gasoline',89900000,'2.0L Turbo I4'),
(3,'Macan','GTS','Gasoline',127000000,'2.9L V6'),
(3,'Cayenne','Base','Gasoline',133100000,'3.0L V6'),
(3,'Cayenne','E-Hybrid','Hybrid',145000000,'3.0L V6 Hybrid'),
(4,'Taycan','Base','Electric',129900000,'Single Motor'),
(4,'Taycan','Turbo','Electric',209800000,'Dual Motor'),
(4,'Macan Electric','4','Electric',99100000,'Dual Motor'),
(4,'Macan Electric','Turbo','Electric',138500000,'Dual Motor');

DROP PROCEDURE IF EXISTS INSERT_SAMPLE_DATA;

DELIMITER //
CREATE PROCEDURE INSERT_SAMPLE_DATA()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE model_no INT;
    DECLARE customer_no INT;
    DECLARE salesman_no INT;

    WHILE i <= 50 DO
        SET model_no = ((i - 1) MOD 16) + 1;
        INSERT INTO IMPORT_HISTORY(model_id,import_date,import_country,import_price,arrival_port,manager_id)
        VALUES (
            model_no,
            DATE_ADD('2026-01-01', INTERVAL i DAY),
            CASE i MOD 3 WHEN 0 THEN 'Germany' WHEN 1 THEN 'Finland' ELSE 'Slovakia' END,
            70000000 + model_no * 3500000 + (i MOD 12) * 1000000,
            CASE i MOD 3 WHEN 0 THEN '부산항' WHEN 1 THEN '인천항' ELSE '평택항' END,
            1
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 45 DO
        SET model_no = ((i - 1) MOD 16) + 1;
        INSERT INTO VEHICLE(import_id,model_id,vin,color,production_year,mileage,status,registered_date)
        VALUES (
            i,
            model_no,
            CONCAT('WP0ZZZ99ZTS', LPAD(i, 6, '0')),
            CASE i MOD 6 WHEN 0 THEN 'Black' WHEN 1 THEN 'White' WHEN 2 THEN 'Silver' WHEN 3 THEN 'Red' WHEN 4 THEN 'Blue' ELSE 'Gray' END,
            2025 + (i MOD 2),
            (i * 13) MOD 300,
            IF(i <= 20, 'SOLD', 'AVAILABLE'),
            DATE_ADD('2026-02-01', INTERVAL i DAY)
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 12 DO
        SET salesman_no = 2 + ((i - 1) MOD 3);
        INSERT INTO CUSTOMER(salesman_id,name,phone,email,address,birth_date,registered_date)
        VALUES (
            salesman_no,
            CONCAT('고객', i),
            CONCAT('010-55', LPAD(i, 2, '0'), '-', LPAD(1000 + i, 4, '0')),
            CONCAT('customer', i, '@email.com'),
            CONCAT('서울시 강남구 테헤란로 ', i),
            DATE_ADD('1980-01-01', INTERVAL i * 400 DAY),
            DATE_ADD('2026-03-01', INTERVAL i DAY)
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 20 DO
        SET customer_no = ((i - 1) MOD 12) + 1;
        SET salesman_no = 2 + ((customer_no - 1) MOD 3);
        INSERT INTO SALE(vehicle_id,customer_id,salesman_id,sale_date,sale_price,payment_method,discount_amount)
        VALUES (
            i,
            customer_no,
            salesman_no,
            DATE_ADD('2026-04-01', INTERVAL i DAY),
            100000000 + i * 3500000,
            CASE i MOD 3 WHEN 0 THEN '할부' WHEN 1 THEN '카드' ELSE '현금' END,
            (i MOD 5) * 1000000
        );
        SET i = i + 1;
    END WHILE;
END //
DELIMITER ;

CALL INSERT_SAMPLE_DATA();
DROP PROCEDURE INSERT_SAMPLE_DATA;

CREATE USER IF NOT EXISTS 'user1'@'localhost' IDENTIFIED BY '1234';
ALTER USER 'user1'@'localhost' IDENTIFIED BY '1234';
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'user1'@'localhost';
GRANT ALL PRIVILEGES ON DBTEST.* TO 'root'@'localhost';
GRANT SELECT ON DBTEST.CAR_CATEGORY TO 'user1'@'localhost';
GRANT SELECT ON DBTEST.CAR_MODEL TO 'user1'@'localhost';
GRANT SELECT ON DBTEST.VEHICLE TO 'user1'@'localhost';
GRANT SELECT, INSERT, UPDATE ON DBTEST.CUSTOMER TO 'user1'@'localhost';
GRANT SELECT, INSERT ON DBTEST.SALE TO 'user1'@'localhost';
GRANT UPDATE(status) ON DBTEST.VEHICLE TO 'user1'@'localhost';
FLUSH PRIVILEGES;

SELECT 'USER_ACCOUNT' table_name, COUNT(*) row_count FROM USER_ACCOUNT
UNION ALL SELECT 'CAR_CATEGORY', COUNT(*) FROM CAR_CATEGORY
UNION ALL SELECT 'CAR_MODEL', COUNT(*) FROM CAR_MODEL
UNION ALL SELECT 'IMPORT_HISTORY', COUNT(*) FROM IMPORT_HISTORY
UNION ALL SELECT 'VEHICLE', COUNT(*) FROM VEHICLE
UNION ALL SELECT 'CUSTOMER', COUNT(*) FROM CUSTOMER
UNION ALL SELECT 'SALE', COUNT(*) FROM SALE;
