# Test case

Chạy app thật với PostgreSQL trong Docker, dùng dữ liệu mẫu trong seed.sql, gọi API bằng curl.
Ngày test 21/12/2026.

| STT | Test case | Kết quả mong muốn | Kết quả thực tế |
|---|---|---|---|
| 1 | Tạo khách hàng hợp lệ | Thành công | 201, có mã khách hàng tự sinh |
| 2 | Tạo khách hàng trùng CCCD | Thất bại | 409 NATIONAL_ID_EXISTS |
| 3 | Tạo khách hàng thiếu thông tin | Thất bại | 400, báo lỗi từng field (fullName, nationalId, phone) |
| 4 | Mở tài khoản cho khách hàng không tồn tại | Thất bại | 404 CUSTOMER_NOT_FOUND |
| 5 | Xóa khách hàng đã có tài khoản | Thất bại | 409 CUSTOMER_HAS_ACCOUNT |
| 6 | Nạp 1.000.000 | Số dư tăng 1.000.000 | 201, số dư từ 0 lên 1.000.000 |
| 7 | Nạp số tiền âm hoặc bằng 0 | Thất bại | 400, số dư không đổi |
| 8 | Rút tiền trong số dư | Thành công | 201, 1.000.000 còn 600.000 (rút 400.000) |
| 9 | Rút vượt số dư | Thất bại | 422 INSUFFICIENT_BALANCE, số dư không đổi |
| 10 | Chuyển tiền giữa 2 tài khoản hợp lệ | Thành công | 201, nguồn trừ 1.000.000, đích cộng 1.000.000, có 2 dòng biến động số dư |
| 11 | Chuyển cho chính tài khoản nguồn | Thất bại | 400 SAME_ACCOUNT_TRANSFER |
| 12 | Chuyển vượt số dư | Thất bại | 422, cả 2 số dư không đổi |
| 13 | Giao dịch với tài khoản bị khóa | Thất bại | 409 ACCOUNT_NOT_ACTIVE (thử nạp, rút, chuyển đi, chuyển đến) |
| 14 | Chuyển tiền đến tài khoản không tồn tại | Thất bại | 404 ACCOUNT_NOT_FOUND |
| 15 | Đóng tài khoản còn số dư | Thất bại | 409 ACCOUNT_BALANCE_NOT_ZERO |
| 16 | Mở lại tài khoản đã đóng | Thất bại | 409 ACCOUNT_ALREADY_CLOSED |
| 17 | Lỗi giữa lúc chuyển tiền | Rollback toàn bộ | Xem ghi chú bên dưới |
| 18 | Tìm kiếm và phân trang | Trả về đúng | Đúng số lượng, page/size/totalElements đúng. Sort sai tên field thì 400 |
| 19 | Lịch sử giao dịch của tài khoản | Đúng biến động | Số dư trước và sau của các giao dịch nối tiếp nhau đúng |
| 20 | Thống kê số dư và giao dịch | Đúng kết quả | SQL và Stream ra giống nhau, khớp với câu SQL tự viết để đối chiếu |

Ghi chú test 17: tạo một trigger trong database để câu insert vào balance_histories của tài khoản đích bị lỗi (lúc này số dư đã update và giao dịch đã insert). Sau khi gọi chuyển tiền bị lỗi 500, số dư hai tài khoản, số dòng transactions (9) và số dòng balance_histories (11) đều giữ nguyên như trước. Xóa trigger rồi chuyển lại thì thành công.

Test thêm:
- Gọi sai đường dẫn, sai method, id sai kiểu (ví dụ /customers/abc) thì trả 404, 405, 400.
- Đổi khách hàng sang INACTIVE rồi mở tài khoản thì bị 409 CUSTOMER_NOT_ACTIVE.
- Gọi 60 request rút 100.000 cùng lúc từ tài khoản có 4.500.000: 45 thành công, 15 bị từ chối, số dư cuối bằng 0.
- Gọi 50 lệnh chuyển chéo qua lại giữa 2 tài khoản cùng lúc: đều thành công, không bị deadlock, tổng số dư không đổi.

Chưa có unit test tự động.
