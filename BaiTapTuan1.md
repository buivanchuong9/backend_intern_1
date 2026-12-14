# BÀI TẬP BACKEND INTERN – TUẦN 1

## 1. Đề bài: Mini Banking System

Xây dựng hệ thống Backend quản lý khách hàng, tài khoản ngân hàng và giao dịch bằng Java Spring Boot.

**Thời gian thực hiện:** 5 ngày làm việc.

**Mục tiêu:**
- Nắm vững kiến thức Java Core và OOP cơ bản.
- Hiểu cách tổ chức một dự án Spring Boot.
- Biết thiết kế và thao tác với Database.
- Xây dựng được REST API.
- Biết phân tích và xử lý logic nghiệp vụ.
- Biết kiểm thử API, đọc log và debug source code.

## 2. Công nghệ sử dụng

- Java 17.
- Spring Boot 3.x.
- Maven.
- PostgreSQL.
- Spring Data JPA, Hibernate.
- Postman.
- IntelliJ IDEA.
- Git, GitLab.

## 3. Kiến thức cần tìm hiểu

### 3.1. Java Core

- Class, Object, Constructor.
- Encapsulation, Inheritance, Polymorphism, Abstraction.
- Interface và Abstract Class.
- Access Modifier.
- List, Set, Map.
- Generic.
- Enum.
- Exception và Custom Exception.
- Lambda Expression và Stream API.
- BigDecimal.
- LocalDate, LocalDateTime.
- equals() và hashCode().

### 3.2. Database

- Primary Key, Foreign Key.
- Unique, Not Null, Default.
- Quan hệ One-to-One, One-to-Many, Many-to-Many.
- SELECT, INSERT, UPDATE, DELETE.
- JOIN, GROUP BY, HAVING, ORDER BY.
- Index.
- Transaction, Commit, Rollback.

### 3.3. Spring Boot

- Spring Framework và Spring Boot.
- IoC, Dependency Injection, Spring Bean.
- Các annotation cơ bản trong Spring Boot.
- Controller, Service, Repository.
- Entity, DTO, Request, Response.
- Spring Data JPA.
- JPQL và Native Query.
- REST API, HTTP Method, HTTP Status Code.
- Validation.
- Global Exception Handler.
- Transaction Management.
- Pagination và Sorting.
- Logging.

## 4. Yêu cầu nghiệp vụ

### 4.1. Quản lý khách hàng

Thông tin khách hàng bao gồm tối thiểu:

- ID.
- Mã khách hàng.
- Họ và tên.
- Ngày sinh.
- Số CCCD.
- Số điện thoại.
- Email.
- Địa chỉ.
- Trạng thái.
- Ngày tạo.
- Ngày cập nhật.

Chức năng cần thực hiện:

- Tạo mới khách hàng.
- Cập nhật thông tin khách hàng.
- Xóa khách hàng.
- Xem chi tiết khách hàng.
- Tìm kiếm khách hàng theo mã, họ tên, CCCD, số điện thoại và trạng thái.
- Phân trang và sắp xếp danh sách khách hàng.

Điều kiện nghiệp vụ:

- Mã khách hàng được hệ thống tự sinh và không được trùng.
- Số CCCD không được trùng.
- Họ tên, CCCD và số điện thoại không được để trống.
- Email phải đúng định dạng nếu được cung cấp.
- Không được xóa khách hàng đã có tài khoản ngân hàng.

### 4.2. Quản lý tài khoản ngân hàng

Thông tin tài khoản bao gồm tối thiểu:

- ID.
- Số tài khoản.
- Khách hàng sở hữu.
- Loại tài khoản.
- Số dư.
- Trạng thái.
- Ngày tạo.
- Ngày cập nhật.

Loại tài khoản:

- PAYMENT: Tài khoản thanh toán.
- SAVING: Tài khoản tiết kiệm.

Trạng thái tài khoản:

- ACTIVE: Đang hoạt động.
- LOCKED: Bị khóa.
- CLOSED: Đã đóng.

Chức năng cần thực hiện:

- Mở tài khoản cho khách hàng.
- Xem chi tiết tài khoản.
- Tra cứu số dư tài khoản.
- Tìm kiếm danh sách tài khoản.
- Tra cứu danh sách tài khoản theo khách hàng.
- Khóa tài khoản.
- Mở khóa tài khoản.
- Đóng tài khoản.

Điều kiện nghiệp vụ:

- Một khách hàng có thể sở hữu nhiều tài khoản.
- Khách hàng phải tồn tại và đang hoạt động mới được mở tài khoản.
- Số tài khoản được hệ thống tự sinh và không được trùng.
- Số dư mặc định khi mở tài khoản bằng 0.
- Số dư tài khoản không được âm.
- Chỉ được đóng tài khoản khi số dư bằng 0.
- Không được thực hiện giao dịch trên tài khoản bị khóa hoặc đã đóng.
- Tài khoản đã đóng không được mở lại.
- Trong phạm vi tuần 1, cả hai loại tài khoản sử dụng chung quy tắc giao dịch, chưa yêu cầu tính lãi tiết kiệm.

### 4.3. Quản lý giao dịch

Thông tin giao dịch bao gồm tối thiểu:

- ID.
- Mã giao dịch.
- Tài khoản nguồn.
- Tài khoản đích.
- Loại giao dịch.
- Số tiền giao dịch.
- Số dư trước giao dịch.
- Số dư sau giao dịch.
- Nội dung giao dịch.
- Trạng thái giao dịch.
- Thời gian giao dịch.

Loại giao dịch:

- DEPOSIT: Nạp tiền.
- WITHDRAW: Rút tiền.
- TRANSFER: Chuyển tiền.

Chức năng cần thực hiện:

- Nạp tiền vào tài khoản.
- Rút tiền từ tài khoản.
- Chuyển tiền giữa hai tài khoản.
- Xem chi tiết giao dịch.
- Tra cứu lịch sử giao dịch của tài khoản.
- Tìm kiếm giao dịch theo loại giao dịch, số tài khoản và khoảng thời gian.
- Phân trang và sắp xếp lịch sử giao dịch.

Điều kiện nghiệp vụ:

- Mã giao dịch không được trùng.
- Số tiền giao dịch phải lớn hơn 0.
- Tài khoản thực hiện giao dịch phải tồn tại và đang hoạt động.
- Không được rút hoặc chuyển tiền vượt quá số dư tài khoản.
- Không được chuyển tiền cho chính tài khoản nguồn.
- Khi chuyển tiền, phải cập nhật số dư của cả hai tài khoản.
- Nếu xảy ra lỗi trong quá trình giao dịch, toàn bộ thay đổi dữ liệu phải được rollback.
- Giao dịch thành công phải lưu lại lịch sử biến động số dư.
- Đối với chuyển tiền, phải lưu được biến động số dư của cả tài khoản nguồn và tài khoản đích.
- Không được chỉnh sửa hoặc xóa giao dịch đã thành công.
- Sử dụng BigDecimal để xử lý các giá trị liên quan đến tiền.

### 4.4. Thống kê

Xây dựng chức năng thống kê:

- Tổng số lượng khách hàng.
- Tổng số lượng tài khoản theo trạng thái.
- Tổng số dư của tất cả tài khoản.
- Tổng số dư theo từng khách hàng.
- Tổng số tiền nạp và rút theo khoảng thời gian.
- Top 5 khách hàng có tổng số dư cao nhất.

Yêu cầu thực hiện thống kê bằng SQL và Java Stream API để hiểu sự khác biệt giữa hai cách xử lý.

## 5. Danh sách REST API cần xây dựng

| Method | Endpoint | Chức năng |
|---|---|---|
| POST | /api/customers | Tạo khách hàng |
| PUT | /api/customers/{id} | Cập nhật khách hàng |
| DELETE | /api/customers/{id} | Xóa khách hàng |
| GET | /api/customers/{id} | Chi tiết khách hàng |
| GET | /api/customers | Tìm kiếm khách hàng |
| POST | /api/accounts | Mở tài khoản |
| GET | /api/accounts/{id} | Chi tiết tài khoản |
| GET | /api/accounts | Tìm kiếm tài khoản |
| GET | /api/customers/{id}/accounts | Danh sách tài khoản của khách hàng |
| GET | /api/accounts/{id}/balance | Tra cứu số dư |
| PATCH | /api/accounts/{id}/status | Thay đổi trạng thái tài khoản |
| POST | /api/transactions/deposit | Nạp tiền |
| POST | /api/transactions/withdraw | Rút tiền |
| POST | /api/transactions/transfer | Chuyển tiền |
| GET | /api/transactions/{id} | Chi tiết giao dịch |
| GET | /api/transactions | Tìm kiếm giao dịch |
| GET | /api/accounts/{id}/transactions | Lịch sử giao dịch của tài khoản |
| GET | /api/statistics/overview | Thống kê tổng quan |
| GET | /api/statistics/customers | Thống kê theo khách hàng |
| GET | /api/statistics/transactions | Thống kê giao dịch |

## 6. Yêu cầu kỹ thuật

- Tự khởi tạo Spring Boot Project bằng Maven.
- Tự thiết kế Database và vẽ ERD.
- Tự thiết kế Request và Response cho từng API.
- Tổ chức source code theo mô hình Controller – Service – Repository.
- Không viết logic nghiệp vụ trong Controller.
- Không trả trực tiếp Entity ra API.
- Sử dụng DTO để trao đổi dữ liệu.
- Sử dụng Interface phù hợp khi thiết kế Service.
- Sử dụng Constructor Injection.
- Validate dữ liệu đầu vào.
- Xử lý Exception tập trung.
- Chuẩn hóa cấu trúc API Response và Error Response.
- Sử dụng HTTP Status Code phù hợp.
- Sử dụng Transaction cho nghiệp vụ cập nhật số dư.
- Bổ sung Logging cho các nghiệp vụ quan trọng.
- Không hardcode thông tin cấu hình và mật khẩu Database trong source code.
- Tuân thủ quy tắc đặt tên class, method và variable trong Java.
- Hạn chế viết code trùng lặp.
- Không để toàn bộ logic xử lý trong một method.

## 7. Các trường hợp kiểm thử bắt buộc

| STT | Test case | Kết quả mong muốn |
|---|---|---|
| 1 | Tạo khách hàng hợp lệ | Thành công |
| 2 | Tạo khách hàng trùng CCCD | Thất bại |
| 3 | Tạo khách hàng thiếu thông tin bắt buộc | Thất bại |
| 4 | Mở tài khoản cho khách hàng không tồn tại | Thất bại |
| 5 | Xóa khách hàng đã có tài khoản | Thất bại |
| 6 | Nạp tiền 1.000.000 VNĐ | Số dư tăng 1.000.000 |
| 7 | Nạp tiền với số tiền âm hoặc bằng 0 | Thất bại |
| 8 | Rút tiền trong phạm vi số dư | Thành công |
| 9 | Rút tiền vượt quá số dư | Thất bại |
| 10 | Chuyển tiền giữa hai tài khoản hợp lệ | Thành công |
| 11 | Chuyển tiền cho chính tài khoản nguồn | Thất bại |
| 12 | Chuyển tiền vượt quá số dư | Thất bại |
| 13 | Giao dịch với tài khoản bị khóa | Thất bại |
| 14 | Chuyển tiền đến tài khoản không tồn tại | Thất bại |
| 15 | Đóng tài khoản còn số dư | Thất bại |
| 16 | Mở lại tài khoản đã đóng | Thất bại |
| 17 | Phát sinh lỗi trong quá trình chuyển tiền | Rollback toàn bộ |
| 18 | Tìm kiếm và phân trang dữ liệu | Trả về đúng kết quả |
| 19 | Tra cứu lịch sử giao dịch | Trả về đúng biến động |
| 20 | Thống kê số dư và giao dịch | Trả về đúng kết quả |

Đối với các giao dịch thất bại, phải đảm bảo số dư tài khoản không bị thay đổi.

## 8. Kế hoạch thực hiện

| Ngày | Nội dung | Kết quả cần đạt |
|---|---|---|
| Ngày 1 | Java Core, OOP, SQL, thiết kế Database, khởi tạo Spring Boot | Project chạy được và kết nối Database |
| Ngày 2 | Spring Boot, JPA, REST API | Hoàn thành API quản lý khách hàng |
| Ngày 3 | DTO, Validation, Exception Handling | Hoàn thành API quản lý tài khoản |
| Ngày 4 | Business Logic, BigDecimal, Transaction | Hoàn thành API nạp, rút và chuyển tiền |
| Ngày 5 | Stream API, thống kê, kiểm thử, refactor | Hoàn thiện project và demo |

## 9. Kết quả cần bàn giao

- Source code hoàn chỉnh trên Git.
- File README.md hướng dẫn cài đặt và chạy project.
- Sơ đồ ERD.
- Script SQL khởi tạo Database.
- Script SQL tạo dữ liệu mẫu.
- Postman Collection chứa toàn bộ API.
- Danh sách test case và kết quả kiểm thử.

## 10. Tiêu chí đánh giá

| Nội dung | Điểm |
|---|---:|
| Java Core và OOP | 25 |
| Spring Boot và REST API | 25 |
| Database và SQL | 15 |
| Tư duy xử lý nghiệp vụ | 20 |
| Tổ chức source code và Clean Code | 10 |
| Git, tài liệu và kiểm thử | 5 |
| **Tổng điểm** | **100** |

## 11. Quy định thực hiện

- Chủ động tìm hiểu tài liệu và kiến thức cần thiết.
- Được phép sử dụng AI và các nguồn tài liệu để hỗ trợ học tập.
- Không sao chép source code khi chưa hiểu cách hoạt động.
- Phải giải thích được toàn bộ source code đã triển khai.
- Commit và push code lên Git hằng ngày.
- Báo cáo tiến độ, các nội dung đã hoàn thành và khó khăn gặp phải cuối mỗi ngày.
- Cuối tuần thực hiện demo, review source code và trả lời các câu hỏi kỹ thuật.
- Có thể được yêu cầu chỉnh sửa hoặc bổ sung nghiệp vụ trực tiếp trong buổi review.

## 12. Expected Output

Sau khi hoàn thành bài tập, Intern cần có khả năng:

- Tự khởi tạo và xây dựng một dự án Java Spring Boot từ đầu.
- Hiểu và áp dụng được Java Core, OOP vào bài toán thực tế.
- Tự thiết kế Database và viết SQL.
- Tự xây dựng REST API kết nối Database.
- Hiểu luồng xử lý từ khi nhận Request đến khi trả về Response.
- Tự viết logic xử lý nghiệp vụ, không chỉ thực hiện CRUD.
- Biết xử lý lỗi, validation và transaction.
- Biết đọc log, debug và tìm nguyên nhân lỗi.
- Có khả năng đọc, hiểu và chỉnh sửa source code Java Spring Boot.

**Mục tiêu quan trọng nhất: Hiểu được code mình viết, biết tại sao cần viết như vậy và có khả năng tự triển khai một yêu cầu mới.**