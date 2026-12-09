-- Run on the database initialized by the backend. Existing questions are preserved.
SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO difficulties (level_name) VALUES ('Dễ'), ('Trung bình'), ('Khó') ON DUPLICATE KEY UPDATE level_name = difficulties.level_name;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Đâu là thủ đô của nước Pháp?', d.difficulty_id, 'Địa lý', 'Paris là thủ đô của nước Pháp.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Đâu là thủ đô của nước Pháp?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Berlin', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Madrid', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Paris', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Rome', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Một năm nhuận có bao nhiêu ngày?', d.difficulty_id, 'Khoa học', 'Năm nhuận có thêm ngày 29 tháng 2.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Một năm nhuận có bao nhiêu ngày?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '365', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '366', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '364', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '367', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Ai là tác giả của Truyện Kiều?', d.difficulty_id, 'Văn học', 'Truyện Kiều do đại thi hào Nguyễn Du sáng tác.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Ai là tác giả của Truyện Kiều?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Nguyễn Du', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Nguyễn Trãi', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Hồ Xuân Hương', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Tố Hữu', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Hành tinh nào gần Mặt Trời nhất?', d.difficulty_id, 'Thiên văn', 'Sao Thủy có quỹ đạo gần Mặt Trời nhất.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Hành tinh nào gần Mặt Trời nhất?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Sao Kim', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Sao Hỏa', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Sao Thủy', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Sao Mộc', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Nước có công thức hóa học nào?', d.difficulty_id, 'Khoa học', 'Một phân tử nước gồm hai nguyên tử hydro và một nguyên tử oxy.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Nước có công thức hóa học nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'CO2', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'H2O', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'O2', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'NaCl', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Tam giác có bao nhiêu cạnh?', d.difficulty_id, 'Toán học', 'Tam giác là đa giác có ba cạnh.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Tam giác có bao nhiêu cạnh?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '2', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '3', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '4', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '5', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Đơn vị đo cường độ dòng điện là gì?', d.difficulty_id, 'Vật lý', 'Ampe là đơn vị cường độ dòng điện trong hệ SI.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Dễ'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Đơn vị đo cường độ dòng điện là gì?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Vôn', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Oát', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Ampe', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Ôm', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Việt Nam chính thức gia nhập WTO vào năm nào?', d.difficulty_id, 'Lịch sử', 'Việt Nam trở thành thành viên WTO ngày 11 tháng 1 năm 2007.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Việt Nam chính thức gia nhập WTO vào năm nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '2005', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '2006', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '2007', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '2008', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Nguyên tố có số hiệu nguyên tử 6 là gì?', d.difficulty_id, 'Hóa học', 'Carbon có 6 proton trong hạt nhân.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Nguyên tố có số hiệu nguyên tử 6 là gì?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Oxy', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Carbon', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Nitơ', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Heli', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Ai đề xuất thuyết tương đối rộng?', d.difficulty_id, 'Vật lý', 'Albert Einstein công bố thuyết tương đối rộng năm 1915.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Ai đề xuất thuyết tương đối rộng?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Isaac Newton', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Albert Einstein', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Galileo Galilei', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Niels Bohr', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Quốc gia nào có thủ đô là Canberra?', d.difficulty_id, 'Địa lý', 'Canberra là thủ đô của Australia.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Quốc gia nào có thủ đô là Canberra?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Canada', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'New Zealand', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Australia', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Nam Phi', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Trong máy tính, CPU là viết tắt của cụm nào?', d.difficulty_id, 'Công nghệ', 'CPU là bộ xử lý trung tâm.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Trong máy tính, CPU là viết tắt của cụm nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Central Processing Unit', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Computer Power Utility', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Control Program Unit', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Central Program User', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Số nguyên tố nhỏ nhất lớn hơn 20 là số nào?', d.difficulty_id, 'Toán học', '23 chỉ có hai ước nguyên dương là 1 và 23.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Số nguyên tố nhỏ nhất lớn hơn 20 là số nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '21', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '22', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '23', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '25', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Tác phẩm Dế Mèn phiêu lưu ký do ai sáng tác?', d.difficulty_id, 'Văn học', 'Tô Hoài là tác giả Dế Mèn phiêu lưu ký.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Trung bình'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Tác phẩm Dế Mèn phiêu lưu ký do ai sáng tác?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Nam Cao', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Tô Hoài', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Ngô Tất Tố', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Vũ Trọng Phụng', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Định lý cuối cùng của Fermat được Andrew Wiles công bố chứng minh hoàn chỉnh vào năm nào?', d.difficulty_id, 'Toán học', 'Chứng minh hoàn chỉnh được xuất bản năm 1995.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Định lý cuối cùng của Fermat được Andrew Wiles công bố chứng minh hoàn chỉnh vào năm nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1993', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1995', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1998', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '2001', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Ký hiệu hóa học W thuộc nguyên tố nào?', d.difficulty_id, 'Hóa học', 'W là ký hiệu của Wolfram, còn được gọi là tungsten.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Ký hiệu hóa học W thuộc nguyên tố nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Wolfram', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Vanadi', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Bismuth', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Thủy ngân', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Vệ tinh tự nhiên lớn nhất trong Hệ Mặt Trời là gì?', d.difficulty_id, 'Thiên văn', 'Ganymede là vệ tinh của Sao Mộc và lớn nhất Hệ Mặt Trời.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Vệ tinh tự nhiên lớn nhất trong Hệ Mặt Trời là gì?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Titan', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Europa', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Ganymede', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Callisto', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Hiệp ước Maastricht được ký năm nào?', d.difficulty_id, 'Lịch sử', 'Hiệp ước Maastricht được ký ngày 7 tháng 2 năm 1992.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Hiệp ước Maastricht được ký năm nào?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1989', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1992', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1995', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, '1999', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Thuật toán Dijkstra giải bài toán nào với trọng số cạnh không âm?', d.difficulty_id, 'Công nghệ', 'Dijkstra tìm đường đi ngắn nhất từ một đỉnh nguồn khi các trọng số không âm.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Thuật toán Dijkstra giải bài toán nào với trọng số cạnh không âm?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Sắp xếp', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Tìm đường đi ngắn nhất', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Mã hóa dữ liệu', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Tìm cây nhị phân', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Hằng số Planck thường được ký hiệu là gì?', d.difficulty_id, 'Vật lý', 'Hằng số Planck được ký hiệu h.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Hằng số Planck thường được ký hiệu là gì?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'h', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'c', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'G', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'k', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

INSERT INTO questions (content, difficulty_id, category, explanation, active, version)
SELECT 'Tác giả của tiểu thuyết Trăm năm cô đơn là ai?', d.difficulty_id, 'Văn học', 'Gabriel García Márquez sáng tác Trăm năm cô đơn.', TRUE, 0
FROM difficulties d WHERE d.level_name = 'Khó'
AND NOT EXISTS (SELECT 1 FROM questions WHERE content = 'Tác giả của tiểu thuyết Trăm năm cô đơn là ai?' AND difficulty_id = d.difficulty_id);
SET @new_sample_id = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Jorge Luis Borges', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Gabriel García Márquez', TRUE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Pablo Neruda', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;
INSERT INTO answers (question_id, answer_text, is_correct, active) SELECT @new_sample_id, 'Mario Vargas Llosa', FALSE, TRUE WHERE @new_sample_id IS NOT NULL;

COMMIT;
