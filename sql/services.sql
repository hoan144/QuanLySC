CREATE DATABASE IF NOT EXISTS quanlisc
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE quanlisc;

CREATE TABLE IF NOT EXISTS services (
    service_id     VARCHAR(20)   NOT NULL PRIMARY KEY,
    service_name   VARCHAR(100)  NOT NULL,
    service_type   VARCHAR(50)   NOT NULL,
    unit           VARCHAR(30)   NOT NULL,
    price          DECIMAL(12,0) NOT NULL CHECK (price >= 0),
    stock_quantity INT           NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO services (service_id, service_name, service_type, unit, price, stock_quantity) VALUES
('DV01', 'Nước suối Aquafina',    'Đồ uống',       'Chai',  10000,  100),
('DV02', 'Nước tăng lực Sting',   'Đồ uống',       'Chai',  15000,   80),
('DV03', 'Nước điện giải Revive', 'Đồ uống',       'Chai',  15000,   60),
('DV04', 'Quả cầu lông lẻ',       'Dụng cụ',       'Quả',   20000,  120),
('DV05', 'Ống cầu lông Hải Yến',  'Dụng cụ',       'Ống',  230000,   25),
('DV06', 'Quấn cán vợt',          'Dụng cụ',       'Cái',   25000,   50),
('DV07', 'Thuê vợt cầu lông',     'Thuê thiết bị', 'Chiếc', 40000,   15),
('DV08', 'Thuê giày cầu lông',    'Thuê thiết bị', 'Đôi',   50000,   10),
('DV09', 'Khăn lau mồ hôi',       'Khác',          'Chiếc', 15000,   40);
