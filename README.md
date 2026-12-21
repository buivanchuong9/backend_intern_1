# Mini Banking System

Bài tập tuần 1: backend quản lý khách hàng, tài khoản ngân hàng và giao dịch.
Làm bằng Java 17, Spring Boot 3.5, Spring Data JPA, PostgreSQL, Maven.

## Chạy project

Cần có JDK 17 và Docker.

```
cd baitap
cp .env.example .env
docker compose up -d
./mvnw spring-boot:run
```

- Trong `.env` sửa lại `POSTGRES_PASSWORD` cho mình.
- Lần đầu `docker compose up` thì Postgres tự chạy `schema.sql` (tạo bảng) và `seed.sql` (dữ liệu mẫu). Chỉ chạy lần đầu thôi, muốn tạo lại thì `docker compose down -v` rồi up lại (mất hết dữ liệu).
- App chạy ở http://localhost:8080
- Nếu chạy bằng IntelliJ thì để Working directory là thư mục `baitap`.

Dữ liệu mẫu có 4 khách hàng, 4 tài khoản (1000000001 đến 1000000004, tài khoản 1000000004 đang bị khóa) và 5 giao dịch.

## Cấu trúc

Chia 3 lớp Controller - Service - Repository:

- controller: nhận request, validate bằng `@Valid`, gọi service rồi trả kết quả. Không viết logic ở đây.
- service: xử lý nghiệp vụ, có interface và impl. Chỗ nào ném lỗi thì ném `BusinessException`.
- repository: làm việc với database, tìm kiếm động dùng Specification.
- entity: map với bảng. dto: request/response. mapper: đổi qua lại giữa entity và dto.
- exception: `ErrorCode`, `BusinessException`, `GlobalExceptionHandler` (bắt lỗi tập trung).
- common: `ApiResponse`, `ErrorResponse`, `PageResponse`.

Response thành công: `{ "success": true, "message": "...", "data": ... }`
Response lỗi: `{ "code": "...", "message": "...", "errors": ..., "timestamp": "..." }`

## API

Khách hàng
- POST /api/customers (tạo)
- PUT /api/customers/{id} (sửa)
- DELETE /api/customers/{id} (xóa, không xóa được nếu đã có tài khoản)
- GET /api/customers/{id}
- GET /api/customers (tìm theo customerCode, fullName, nationalId, phone, status, có phân trang)
- GET /api/customers/{id}/accounts

Tài khoản
- POST /api/accounts
- GET /api/accounts/{id}
- GET /api/accounts (tìm theo accountNumber, customerId, accountType, status)
- GET /api/accounts/{id}/balance
- PATCH /api/accounts/{id}/status (khóa, mở khóa, đóng)
- GET /api/accounts/{id}/transactions

Giao dịch
- POST /api/transactions/deposit
- POST /api/transactions/withdraw
- POST /api/transactions/transfer
- GET /api/transactions/{id}
- GET /api/transactions (tìm theo type, accountNumber, fromDate, toDate)

Thống kê
- GET /api/statistics/overview
- GET /api/statistics/customers (thêm `?top=5` để lấy top 5)
- GET /api/statistics/transactions (fromDate, toDate)

Danh sách thì có `page`, `size`, `sort`, ví dụ `?page=0&size=10&sort=createdAt,desc`.
Mấy API thống kê có thêm `?method=SQL` hoặc `?method=STREAM`.

## Một số điểm cần nhớ

Nạp, rút, chuyển tiền đều nằm trong `@Transactional`. Nếu lỗi giữa chừng thì số dư, giao dịch và lịch sử biến động đều bị rollback hết.

Khi cập nhật số dư thì khóa dòng tài khoản bằng `select ... for update`, để hai request cùng lúc không ghi đè số dư của nhau. Chuyển tiền khóa cả hai tài khoản trong một câu query có `order by id` nên không bị deadlock khi hai người chuyển chéo cho nhau.

Tiền dùng `BigDecimal`, so sánh bằng `compareTo`.

Giao dịch đã lưu thì không có API sửa hay xóa.

Thống kê làm hai cách: SQL (database tự group by, sum) và Stream (lấy hết dữ liệu về rồi dùng Java Stream tính). Hai cách ra cùng kết quả.

## Lỗi hay gặp

- `invalid port number: ${POSTGRES_PORT}`: không đọc được file `.env`, kiểm tra lại `baitap/.env`.
- `password authentication failed`: mật khẩu trong `.env` khác mật khẩu lúc tạo container. Chạy `docker compose down -v` rồi up lại.
- `relation "customers" does not exist`: chưa chạy `schema.sql`.

## Tài liệu khác

- ERD: docs/erd/erd.md
- Postman: docs/postman/MiniBanking.postman_collection.json
- Test case: docs/TestCases.md
- SQL: baitap/src/main/resources/db/schema.sql và seed.sql
