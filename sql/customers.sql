-- Phần 2: Khách hàng (dùng chung CSDL quanlisc). Chạy trong phpMyAdmin.
CREATE DATABASE IF NOT EXISTS quanlisc
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quanlisc;

CREATE TABLE IF NOT EXISTS customers (
    customer_id     VARCHAR(20)  NOT NULL,
    full_name       VARCHAR(100) NOT NULL,
    phone           VARCHAR(15)  NOT NULL,
    membership_tier VARCHAR(20)  NOT NULL DEFAULT 'Thường',
    notes           TEXT         NULL,

    CONSTRAINT pk_customers PRIMARY KEY (customer_id),
    CONSTRAINT uq_customers_phone UNIQUE (phone),
    CONSTRAINT chk_customers_tier CHECK (membership_tier IN ('Thường', 'Thân thiết')),

    INDEX idx_customers_full_name (full_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO customers (customer_id, full_name, phone, membership_tier, notes) VALUES
('KH01', 'Nguyễn Văn An',  '0901234567', 'Thân thiết', 'Khách đánh cố định tối thứ 3, 5'),
('KH02', 'Trần Thị Bình',  '0912345678', 'Thường',     'Hay thuê thêm vợt'),
('KH03', 'Lê Hoàng Cường', '0987654321', 'Thân thiết', NULL);
