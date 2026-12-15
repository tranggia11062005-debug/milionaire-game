# Triển khai Ai là triệu phú trên Railway

Tạo môi trường Railway cho ba dịch vụ `frontend`, `backend` và `MySQL`. Railway cấp HTTPS cho frontend. Caddy phục vụ giao diện React và chuyển tiếp `/api` đến Spring Boot qua mạng riêng. Backend kết nối MySQL trong cùng môi trường.

## 1. Tạo MySQL

Trong dự án Railway, chọn **New → Database → MySQL** và giữ tên dịch vụ là `MySQL`. Giữ volume của MySQL để dữ liệu tồn tại qua các lần triển khai. Chỉ giữ kết nối riêng trong môi trường Railway nếu không cần kết nối MySQL từ bên ngoài.

## 2. Tạo hai dịch vụ từ cùng repo GitHub

Kết nối từng dịch vụ với repo `tranggia11062005-debug/milionaire-game` và chọn nhánh `main` sau khi cấu hình đã merge. Trong phần cài đặt, nhập các đường dẫn sau. Railway tìm Dockerfile trong Root Directory.

| Dịch vụ | Root Directory | Đường dẫn Railway Config File | Cổng |
|---|---|---|---|
| `backend` | `/millionaire-game_backend` | `/millionaire-game_backend/railway.toml` | `8083` |
| `frontend` | `/millionaire-game_frontend` | `/millionaire-game_frontend/railway.toml` | `8080` |

Trong **Variables** của backend, thêm các biến sau. Dùng trình chọn reference của Railway nếu tên dịch vụ MySQL đã đổi.

```dotenv
PORT=8083
SERVER_PORT=8083
SPRING_DATASOURCE_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}
SPRING_DATASOURCE_USERNAME=${{MySQL.MYSQLUSER}}
SPRING_DATASOURCE_PASSWORD=${{MySQL.MYSQLPASSWORD}}
SPRING_JPA_HIBERNATE_DDL_AUTO=update
```

Ứng dụng khởi tạo schema trên database mới khi chạy với cấu hình trên. Nếu cần dữ liệu câu hỏi mẫu để demo, nhập `millionaire-game_backend/database/seed-questions.sql` sau khi schema đã sẵn sàng. Dùng tài khoản riêng cho môi trường công khai và giữ dữ liệu tài khoản test ở môi trường thử nghiệm.

Trong **Variables** của frontend, thêm các biến sau.

```dotenv
PORT=8080
BACKEND_URL=http://${{backend.RAILWAY_PRIVATE_DOMAIN}}:8083
```

## 3. Kết nối với CI và kiểm tra URL

1. Trong **Service Settings** của cả hai dịch vụ, bật **Wait for CI** cho nhánh `main`. Railway sẽ đợi workflow GitHub Actions hoàn thành thành công trước khi tự triển khai commit mới.
2. Triển khai MySQL và backend, rồi triển khai frontend. Trong phần **Networking** của frontend, chọn **Generate Domain** với cổng đích 8080.
3. Mở tên miền HTTPS vừa tạo để thấy trang chủ. Mở thêm một đường dẫn ở React Router rồi tải lại để kiểm tra định tuyến. Mở `/api/health` trên cùng tên miền và kiểm tra phản hồi có `"status":"UP"`.
4. Kiểm tra đăng nhập và bắt đầu một lượt chơi với tài khoản và dữ liệu câu hỏi dành cho môi trường này.

- [Railway monorepo](https://docs.railway.com/deployments/monorepo)
- [Railway Wait for CI](https://docs.railway.com/deployments/github-autodeploys#wait-for-ci)
- [Railway MySQL](https://docs.railway.com/databases/mysql)
