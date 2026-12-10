-- Chạy script này trong MySQL Workbench bằng tài khoản có quyền CREATE DATABASE.
-- Các câu lệnh đều an toàn chạy lại; không xóa dữ liệu hiện hữu.
CREATE DATABASE IF NOT EXISTS `millionaire_game`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `millionaire_game`;

CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(100) NOT NULL,
  `username` VARCHAR(50) NOT NULL,
  `email` VARCHAR(254) NOT NULL,
  `password_hash` VARCHAR(100) NOT NULL,
  `role` VARCHAR(20) NOT NULL DEFAULT 'USER',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
