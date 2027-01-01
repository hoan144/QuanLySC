-- Phần 4: Lịch đặt sân (dùng chung CSDL quanlisc). Chạy trong phpMyAdmin.
CREATE DATABASE IF NOT EXISTS quanlisc
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE quanlisc;

CREATE TABLE IF NOT EXISTS bookings (
    booking_id   VARCHAR(20) NOT NULL PRIMARY KEY,
    court_id     VARCHAR(20) NOT NULL,
    customer_id  VARCHAR(20) NOT NULL,
    booking_date DATE        NOT NULL,
    start_time   TIME        NOT NULL,
    end_time     TIME        NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'Đã đặt',
    CHECK (end_time > start_time),
    CHECK (status IN ('Đã đặt', 'Đang chơi', 'Đã thanh toán', 'Hủy')),
    INDEX idx_court_date (court_id, booking_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dữ liệu mẫu (sửa mã KH cho khớp với bảng customers của nhóm)
INSERT INTO bookings (booking_id, court_id, customer_id, booking_date, start_time, end_time, status) VALUES
('DS01', 'S01', 'KH01', CURDATE(), '17:00', '19:00', 'Đã đặt'),
('DS02', 'S02', 'KH02', CURDATE(), '18:00', '20:00', 'Đang chơi');

-- Khi đã có bảng courts và customers (kiểu mã VARCHAR(20)) thì chạy thêm:
-- ALTER TABLE bookings ADD FOREIGN KEY (court_id) REFERENCES courts(court_id);
-- ALTER TABLE bookings ADD FOREIGN KEY (customer_id) REFERENCES customers(customer_id);
