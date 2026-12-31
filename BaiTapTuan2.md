# BÀI TẬP BACKEND INTERN – TUẦN 2

## 1. Đề bài: Mini Banking System – Advanced Business Logic

Tiếp tục phát triển project tuần 1, không tạo project mới. Mục tiêu là nâng cao khả năng lập trình Java, áp dụng OOP, SOLID, Design Pattern và tự phân tích nghiệp vụ.

## 2. Kiến thức cần tìm hiểu

- Java: equals/hashCode, Optional, Comparable, Comparator, Collections, Stream API, Java I/O.
- OOP: Encapsulation, Polymorphism, Composition.
- SOLID, Strategy Pattern, Factory Pattern.
- Spring Boot: Transaction, Propagation, Dirty Checking.
- Database: Locking, Deadlock, Isolation Level, Unique Constraint.
- Testing: JUnit 5, Mockito, Spring Boot Integration Test.
- Clean Code và Refactoring.

## 3. Task 01 – Refactor source code tuần 1

- Kiểm tra cách sử dụng @Immutable và Setter.
- Tìm hiểu Dirty Checking, loại bỏ saveAndFlush() không cần thiết.
- Giảm code trùng lặp, chuẩn hóa naming và format.
- Kiểm tra khoảng thời gian thống kê và hoàn thiện thống kê bằng Stream.
- Bổ sung Postman Collection hoặc Swagger.
- Đảm bảo các chức năng tuần 1 vẫn hoạt động đúng.

## 4. Task 02 – Chính sách phí giao dịch

Bổ sung phân loại khách hàng STANDARD, VIP, PREMIUM.

| Loại khách hàng | Nạp tiền | Rút tiền | Chuyển tiền |
|---|---:|---:|---:|
| STANDARD | Miễn phí | 5.000 VNĐ | 0,1% |
| VIP | Miễn phí | Miễn phí | 0,05% |
| PREMIUM | Miễn phí | Miễn phí | Miễn phí |

### Quy tắc nghiệp vụ

- Phí chuyển tiền của STANDARD và VIP tối thiểu 2.000 VNĐ, tối đa 50.000 VNĐ.
- Phí làm tròn đến đơn vị VNĐ theo HALF_UP; sử dụng BigDecimal.
- Tài khoản nguồn phải đủ số dư thanh toán cả tiền giao dịch và phí.
- Tài khoản đích nhận đủ số tiền chuyển, không bị trừ phí.
- Lưu riêng số tiền giao dịch, phí và lịch sử biến động do thu phí.
- Nếu giao dịch thất bại, không được thu phí.
- Khách hàng hiện tại mặc định là STANDARD.
- Áp dụng OOP, SOLID và Strategy Pattern phù hợp; hạn chế sửa logic cũ khi thêm chính sách mới.

Ví dụ: STANDARD chuyển 10.000.000 VNĐ, phí 10.000 VNĐ, tài khoản nguồn giảm 10.010.000 VNĐ, tài khoản đích tăng 10.000.000 VNĐ.

## 5. Task 03 – Quản lý hạn mức giao dịch

| Hạn mức | STANDARD | VIP | PREMIUM |
|---|---:|---:|---:|
| Tối đa mỗi giao dịch | 20 triệu | 100 triệu | 500 triệu |
| Tổng giao dịch mỗi ngày | 50 triệu | 500 triệu | 2 tỷ |
| Số lần giao dịch mỗi ngày | 10 | 50 | 100 |

- Áp dụng cho giao dịch rút tiền và chuyển tiền, tính chung theo khách hàng trên tất cả tài khoản nguồn.
- Chỉ tính giao dịch thành công, không bao gồm phí.
- Ngày giao dịch tính theo múi giờ Asia/Ho_Chi_Minh.
- Cho phép giao dịch bằng đúng hạn mức, từ chối khi vượt hạn mức.
- Hỗ trợ tra cứu hạn mức đã sử dụng và hạn mức còn lại.
- Đảm bảo nhiều request đồng thời không làm vượt hạn mức.
- Tự thiết kế cách lưu cấu hình và kiểm tra hạn mức.

## 6. Task 04 – Chống trùng giao dịch (Idempotency)

Bổ sung requestId cho các API nạp, rút và chuyển tiền.

| Trường hợp | Kết quả mong muốn |
|---|---|
| requestId mới | Thực hiện giao dịch |
| requestId đã thành công, nội dung giống nhau | Trả lại kết quả cũ, không trừ tiền lần nữa |
| requestId giống nhau, nội dung khác nhau | Báo lỗi conflict |
| Hai request giống nhau gửi đồng thời | Chỉ thực hiện một giao dịch |
| Giao dịch lỗi và rollback toàn bộ | Cho phép retry |

Không chỉ sử dụng existsByRequestId() để kiểm tra trùng. Cần đảm bảo tính nhất quán ở Database và giải thích cách xử lý concurrency.

## 7. Task 05 – Import/Export CSV

### Import khách hàng

Ví dụ dữ liệu:

```csv
fullName,nationalId,phone,email,dateOfBirth
Nguyen Van A,012345678901,0901234567,a@example.com,2000-01-01
Tran Van B,012345678902,0901234568,b@example.com,2001-02-01
```

- Kiểm tra định dạng file và header.
- Validate từng dòng theo quy tắc tuần 1.
- Kiểm tra CCCD trùng trong file và Database.
- Lưu dòng hợp lệ; dòng lỗi không được làm rollback các dòng hợp lệ.
- Trả về tổng số dòng, số dòng thành công, thất bại, số dòng lỗi và nguyên nhân.
- Xử lý file rỗng, dữ liệu sai định dạng, tiếng Việt và trường CSV chứa dấu phẩy.

### Export giao dịch

- Export lịch sử giao dịch theo tài khoản, loại giao dịch và khoảng thời gian.
- File chứa thông tin giao dịch, số tiền, phí, trạng thái và thời gian.
- Dữ liệu export phải khớp điều kiện tìm kiếm.

## 8. Task 06 – Phê duyệt giao dịch Maker/Checker (nâng cao)

Giao dịch chuyển tiền từ 10 triệu VNĐ trở lên phải được phê duyệt trước khi thực hiện. Giao dịch dưới ngưỡng tiếp tục xử lý trực tiếp.

Luồng trạng thái:

```mermaid
flowchart TD
    A[DRAFT] -->|Gửi duyệt| B[PENDING]
    B -->|Từ chối| C[REJECTED]
    B -->|Phê duyệt| D[APPROVED]
    D --> E[SUCCESS]
    D --> F[FAILED]
```

- Maker tạo bản nháp và gửi duyệt; chỉ sửa hoặc xóa khi DRAFT.
- Checker không được là người tạo giao dịch.
- Chưa duyệt thì chưa trừ tiền hoặc thu phí.
- Khi duyệt phải kiểm tra lại số dư, trạng thái tài khoản, phí và hạn mức.
- Không được phê duyệt hoặc thực hiện cùng một giao dịch hai lần.
- Nếu thực hiện thất bại, rollback toàn bộ biến động tiền; lưu trạng thái thất bại bằng cơ chế phù hợp.
- Lưu người tạo, người duyệt, thời gian duyệt, lý do từ chối và lịch sử trạng thái.
- Tích hợp cơ chế chống trùng giao dịch.
- Có thể dùng user giả lập; chưa yêu cầu Spring Security hoặc JWT.

## 9. Task 07 – Kiểm thử tự động

Sử dụng JUnit 5, Mockito và Integration Test với PostgreSQL cho các nghiệp vụ quan trọng.

- Kiểm thử nạp, rút, chuyển tiền và rollback tuần 1.
- Kiểm thử phí theo từng loại khách hàng, phí tối thiểu/tối đa, số dư không đủ trả phí.
- Kiểm thử hạn mức tại biên, vượt hạn mức, nhiều tài khoản và giao dịch đồng thời.
- Kiểm thử request trùng, retry và requestId trùng nhưng nội dung khác.
- Kiểm thử import/export với dữ liệu hợp lệ và không hợp lệ.
- Nếu triển khai Maker/Checker, kiểm thử chuyển trạng thái, tự duyệt, duyệt hai lần và số dư thay đổi trước khi duyệt.
- Tự bổ sung các testcase còn thiếu. Kiểm thử concurrency và rollback bằng Database thực tế, không chỉ mock Repository.

## 10. Yêu cầu kỹ thuật

- Tự phân tích nghiệp vụ, thiết kế API, Entity, Database và testcase; không cung cấp sẵn endpoint hoặc cấu trúc bảng.
- Trình bày giải pháp trước khi triển khai.
- Có SQL migration để nâng cấp Database tuần 1, không xóa dữ liệu cũ.
- Duy trì Controller – Service – Repository, DTO, Validation, Exception Handling và Logging.
- Sử dụng Transaction phù hợp; đảm bảo tính toàn vẹn số dư và lịch sử giao dịch.
- Không hardcode thông tin nhạy cảm; không áp dụng Design Pattern một cách máy móc.
- Commit và push code hằng ngày, báo cáo tiến độ và khó khăn.
- Được sử dụng AI hỗ trợ nhưng phải hiểu và giải thích được toàn bộ code.

## 11. Kế hoạch thực hiện

| Ngày | Công việc |
|---|---|
| Ngày 1 | Fix review tuần 1, OOP, SOLID, phân tích thiết kế |
| Ngày 2 | Chính sách phí và hạn mức |
| Ngày 3 | Idempotency, Import/Export |
| Ngày 4 | Hoàn thiện nghiệp vụ, Maker/Checker nếu đủ tiến độ |
| Ngày 5 | Kiểm thử tự động, refactor, tài liệu và demo |

**Ưu tiên:** Task 01–04 và kiểm thử các nghiệp vụ tương ứng là trọng tâm bắt buộc. Task 05 thực hiện tiếp theo; Task 06 là bài nâng cao nếu đủ thời gian. Không bỏ kiểm thử để chạy theo số lượng chức năng.

## 12. Kết quả bàn giao

- Source code trên Git.
- Tài liệu phân tích nghiệp vụ, thiết kế API và ERD cập nhật.
- SQL migration và dữ liệu mẫu.
- README và Postman Collection cập nhật.
- Source code Unit Test, Integration Test và báo cáo kết quả kiểm thử.
- Demo trực tiếp và giải thích các quyết định kỹ thuật.

## 13. Tiêu chí đánh giá

| Hạng mục | Điểm |
|---|---:|
| Java Core và OOP | 25 |
| SOLID và Design Pattern | 15 |
| Business Logic | 25 |
| Spring Boot và Transaction | 15 |
| Unit Test và Integration Test | 10 |
| Clean Code | 5 |
| Git và tài liệu | 5 |
| **Tổng** | **100** |

Không trừ điểm vì chưa hoàn thành Task 06 nếu các nội dung bắt buộc được thực hiện tốt.

## 14. Expected Output

Sau tuần 2, Intern có khả năng tự phân tích yêu cầu, thiết kế API và Database, áp dụng OOP/SOLID vào nghiệp vụ, xử lý transaction và dữ liệu đồng thời, viết test tự động, debug và refactor code.

**Mục tiêu quan trọng nhất: Tự giải quyết bài toán nghiệp vụ bằng Java, hiểu lý do lựa chọn giải pháp và có khả năng sửa đổi code khi yêu cầu thay đổi.**
