-- Create Database
CREATE DATABASE IF NOT EXISTS cinema_db;
USE cinema_db;

-- Drop tables if they exist
DROP TABLE IF EXISTS booking;
DROP TABLE IF EXISTS seat;

-- Create Seat table
CREATE TABLE seat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    row_name VARCHAR(5) NOT NULL,
    seat_number INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT uq_row_seat UNIQUE (row_name, seat_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create Booking table
CREATE TABLE booking (
    booking_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    movie_name VARCHAR(255) NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    seat_numbers VARCHAR(500) NOT NULL,
    total_seats INT NOT NULL,
    booking_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Sample Data Seeding for Seats (A1 to H10)
-- 8 Rows (A-H), 10 Columns
-- Normalizing statuses: AVAILABLE, BOOKED, BLOCKED
-- Seeding AVAILABLE seats with a few BLOCKED seats (B5, B6, E4, E5, H9, H10)
INSERT INTO seat (row_name, seat_number, status) VALUES
('A', 1, 'AVAILABLE'), ('A', 2, 'AVAILABLE'), ('A', 3, 'AVAILABLE'), ('A', 4, 'AVAILABLE'), ('A', 5, 'AVAILABLE'),
('A', 6, 'AVAILABLE'), ('A', 7, 'AVAILABLE'), ('A', 8, 'AVAILABLE'), ('A', 9, 'AVAILABLE'), ('A', 10, 'AVAILABLE'),
('B', 1, 'AVAILABLE'), ('B', 2, 'AVAILABLE'), ('B', 3, 'AVAILABLE'), ('B', 4, 'AVAILABLE'), ('B', 5, 'BLOCKED'),
('B', 6, 'BLOCKED'), ('B', 7, 'AVAILABLE'), ('B', 8, 'AVAILABLE'), ('B', 9, 'AVAILABLE'), ('B', 10, 'AVAILABLE'),
('C', 1, 'AVAILABLE'), ('C', 2, 'AVAILABLE'), ('C', 3, 'AVAILABLE'), ('C', 4, 'AVAILABLE'), ('C', 5, 'AVAILABLE'),
('C', 6, 'AVAILABLE'), ('C', 7, 'AVAILABLE'), ('C', 8, 'AVAILABLE'), ('C', 9, 'AVAILABLE'), ('C', 10, 'AVAILABLE'),
('D', 1, 'AVAILABLE'), ('D', 2, 'AVAILABLE'), ('D', 3, 'AVAILABLE'), ('D', 4, 'AVAILABLE'), ('D', 5, 'AVAILABLE'),
('D', 6, 'AVAILABLE'), ('D', 7, 'AVAILABLE'), ('D', 8, 'AVAILABLE'), ('D', 9, 'AVAILABLE'), ('D', 10, 'AVAILABLE'),
('E', 1, 'AVAILABLE'), ('E', 2, 'AVAILABLE'), ('E', 3, 'AVAILABLE'), ('E', 4, 'BLOCKED'), ('E', 5, 'BLOCKED'),
('E', 6, 'AVAILABLE'), ('E', 7, 'AVAILABLE'), ('E', 8, 'AVAILABLE'), ('E', 9, 'AVAILABLE'), ('E', 10, 'AVAILABLE'),
('F', 1, 'AVAILABLE'), ('F', 2, 'AVAILABLE'), ('F', 3, 'AVAILABLE'), ('F', 4, 'AVAILABLE'), ('F', 5, 'AVAILABLE'),
('F', 6, 'AVAILABLE'), ('F', 7, 'AVAILABLE'), ('F', 8, 'AVAILABLE'), ('F', 9, 'AVAILABLE'), ('F', 10, 'AVAILABLE'),
('G', 1, 'AVAILABLE'), ('G', 2, 'AVAILABLE'), ('G', 3, 'AVAILABLE'), ('G', 4, 'AVAILABLE'), ('G', 5, 'AVAILABLE'),
('G', 6, 'AVAILABLE'), ('G', 7, 'AVAILABLE'), ('G', 8, 'AVAILABLE'), ('G', 9, 'AVAILABLE'), ('G', 10, 'AVAILABLE'),
('H', 1, 'AVAILABLE'), ('H', 2, 'AVAILABLE'), ('H', 3, 'AVAILABLE'), ('H', 4, 'AVAILABLE'), ('H', 5, 'AVAILABLE'),
('H', 6, 'AVAILABLE'), ('H', 7, 'AVAILABLE'), ('H', 8, 'AVAILABLE'), ('H', 9, 'BLOCKED'), ('H', 10, 'BLOCKED');
