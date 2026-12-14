-- Run manually in MySQL Workbench after Spring Boot has created the tables.
USE millionaire_game;
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO roles (role_name)
VALUES ('ADMIN'), ('PLAYER')
ON DUPLICATE KEY UPDATE role_name = roles.role_name;

INSERT INTO users (username, email, full_name, password_hash, password_plaintext, role_id, status, created_at, version)
SELECT 'admin', 'admin@example.test', 'Quản trị viên',
       '$2a$10$HNi4Yr1OYuEUvnWjC/iMNuX0s1PatXww52jsGeFYRdYblZnIjhJ7W',
       FALSE, role_id, TRUE, CURRENT_TIMESTAMP, 0
FROM roles
WHERE role_name = 'ADMIN'
ON DUPLICATE KEY UPDATE user_id = users.user_id;

INSERT INTO users (username, email, full_name, password_hash, password_plaintext, role_id, status, created_at, version)
SELECT 'player', 'player@example.test', 'Người chơi',
       '$2a$10$Z7atmZdzGWqMSz.AdfQu4eLugeh.qGTpsuER8XD8euYEXMN57qpge',
       FALSE, role_id, TRUE, CURRENT_TIMESTAMP, 0
FROM roles
WHERE role_name = 'PLAYER'
ON DUPLICATE KEY UPDATE user_id = users.user_id;

COMMIT;
