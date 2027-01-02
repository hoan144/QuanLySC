-- chạy sau sql/bookings.sql
USE quanlisc;
CREATE TABLE invoices(
  invoice_id VARCHAR(20) PRIMARY KEY,
  booking_id VARCHAR(20) NOT NULL UNIQUE,
  payment_date DATE NOT NULL,
  court_fee DECIMAL(12,0) NOT NULL,
  service_fee DECIMAL(12,0) NOT NULL,
  total DECIMAL(12,0) NOT NULL,
  notes VARCHAR(255),
  FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
