CREATE DATABASE IF NOT EXISTS airline_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE airline_db;

CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    real_name VARCHAR(50),
    phone VARCHAR(20),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `passenger` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    id_card VARCHAR(30) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    CONSTRAINT fk_passenger_user FOREIGN KEY (user_id) REFERENCES `user`(id)
);

CREATE TABLE IF NOT EXISTS `flight` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    flight_no VARCHAR(20) NOT NULL UNIQUE,
    origin VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    depart_time DATETIME NOT NULL,
    arrive_time DATETIME NOT NULL,
    eco_price DECIMAL(10, 2) NOT NULL,
    eco_seats INT NOT NULL,
    bus_price DECIMAL(10, 2) NOT NULL,
    bus_seats INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ON_TIME' COMMENT 'ON_TIME / DELAYED / CANCELLED'
);

CREATE TABLE IF NOT EXISTS `ticket_order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(40) NOT NULL UNIQUE,
    ticket_no VARCHAR(40),
    user_id BIGINT NOT NULL,
    passenger_id BIGINT NOT NULL,
    flight_id BIGINT NOT NULL,
    cabin_type VARCHAR(20) NOT NULL COMMENT 'ECONOMY / BUSINESS',
    price DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID / PAID / REFUNDED',
    remark VARCHAR(200),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES `user`(id),
    CONSTRAINT fk_order_passenger FOREIGN KEY (passenger_id) REFERENCES `passenger`(id),
    CONSTRAINT fk_order_flight FOREIGN KEY (flight_id) REFERENCES `flight`(id)
);

-- Seed accounts (password: 123456)
INSERT IGNORE INTO `user` (username, password, role, real_name, phone) VALUES
('admin', '123456', 'ADMIN', '系统管理员', '13800000000'),
('alice', '123456', 'USER', '测试旅客', '13900001111');

INSERT IGNORE INTO `passenger` (user_id, name, id_card, phone)
SELECT id, '测试旅客', '310101200601011234', '13900001111' FROM `user` WHERE username = 'alice';

-- Seed flights
INSERT IGNORE INTO `flight` (flight_no, origin, destination, depart_time, arrive_time, eco_price, eco_seats, bus_price, bus_seats, status) VALUES
('MU5101', '上海', '北京', '2027-01-15 08:00:00', '2027-01-15 10:20:00', 860.00, 40, 2100.00, 8, 'ON_TIME'),
('CA1502', '上海', '北京', '2027-01-15 14:30:00', '2027-01-15 16:50:00', 920.00, 35, 2250.00, 6, 'ON_TIME'),
('CZ3524', '上海', '广州', '2027-01-16 09:15:00', '2027-01-16 11:45:00', 780.00, 50, 1980.00, 10, 'ON_TIME'),
('HU7608', '北京', '成都', '2027-01-17 11:00:00', '2027-01-17 14:10:00', 1050.00, 28, 2600.00, 6, 'ON_TIME');
