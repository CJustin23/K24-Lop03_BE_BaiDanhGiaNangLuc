# Bài làm CinemaBox – Database + Backend

Họ tên: (điền họ tên của bạn)
Mã sinh viên: (điền mã sinh viên của bạn)
Lớp: K24-Lop03

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [x] Endpoint GET /api/movies/{id}/showtimes
- [x] F1  - [x] F2  - [x] F3  - [x] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):
- Hoàn thành đầy đủ tầng Intern (I1, I2, I3, `GET /api/movies/{id}/showtimes`) và tầng Fresher (F1 bảng `refunds` kèm đầy đủ ràng buộc PK/FK/UNIQUE/CHECK/NOT NULL/DEFAULT, F2, F3, và API khách hàng `POST /api/customers`, `GET /api/customers/{id}`, `GET /api/customers` kèm phân trang, lọc `memberLevel`, Bean Validation và xử lý lỗi tập trung theo định dạng `ApiError`).
- Đã kiểm chứng toàn bộ bằng `gradle test` (20/20 test xanh) và `gradle bootJar`.

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Chưa triển khai Mục 4.3 (API đặt vé).

### Cách bạn hoàn tác khi thanh toán lỗi

Chưa triển khai Mục 4.3 (API đặt vé).

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `MovieShowtimeTest` (`src/test/java/vn/rikkei/cinemabox/MovieShowtimeTest.java`):
  - `returnsMovieShowtimesInAscendingStartTimeOrder`: kiểm tra `GET /api/movies/1/showtimes` trả 200, đủ 5 trường DTO và sắp xếp theo `startTime` tăng dần.
  - `returnsEmptyListWhenMovieHasNoShowtimes`: kiểm tra phim tồn tại nhưng chưa có suất chiếu trả 200 với mảng rỗng `[]`.
  - `returnsNotFoundWhenMovieDoesNotExist`: kiểm tra phim không tồn tại trả 404 `NOT_FOUND` đúng cấu trúc `ApiError`.
- `CustomerApiTest` (`src/test/java/vn/rikkei/cinemabox/CustomerApiTest.java`):
  - `createCustomer_validWithoutMemberLevel_defaultsToStandardAndCanBeReadBack`: kiểm tra tạo khách hàng hợp lệ trả 201, mặc định `memberLevel = STANDARD`, và đọc lại qua `GET /api/customers/{id}`.
  - `createCustomer_validWithGoldAndNullPhone_returns201`: kiểm tra tạo khách hàng hạng `GOLD` với `phone` để trống (`null`) trả 201.
  - `createCustomer_invalidFieldsIncludingBadPhonePrefix_returns400ValidationFailed`: kiểm tra vi phạm đồng thời nhiều trường (`fullName`, `email`, `phone`, `memberLevel`) trả 400 `VALIDATION_FAILED` kèm `details` đúng tên trường.
  - `createCustomer_invalidPhonePrefix02_returns400ValidationFailed`: kiểm tra số điện thoại sai đầu số (`02...`) trả 400 `VALIDATION_FAILED` với `field = phone`.
  - `createCustomer_duplicateEmail_returns409Conflict`: kiểm tra trùng email trả 409 `CONFLICT`.
  - `createCustomer_malformedJson_returns400BadRequest`: kiểm tra JSON hỏng trả 400 `BAD_REQUEST`, không phát sinh 500.
  - `getCustomerById_notFound_returns404`: kiểm tra xem khách hàng không tồn tại trả 404 `NOT_FOUND`.
  - `listCustomers_defaultsAndPaginationAndFiltering_workCorrectly`: kiểm tra phân trang mặc định (`page=0`, `size=6`), sắp xếp `id` tăng dần, trang cuối, trang vượt quá số trang (trả `content: []` nhưng `totalElements` vẫn đúng), và lọc theo `memberLevel=GOLD`.
  - `listCustomers_invalidQueryParams_return400BadRequest`: kiểm tra `page < 0`, `size < 1`, `size > 25`, tham số không phải số (`page=abc`), và `memberLevel` lạ trả 400 `BAD_REQUEST`.
- `SqlQueriesTest` (`src/test/java/vn/rikkei/cinemabox/SqlQueriesTest.java`):
  - `i1_phimTuoiLon`, `i2_suatPhimHanhDong`, `i3_veNgay05_12`: chạy trực tiếp các tệp SQL tầng Intern trên H2 chế độ MySQL và kiểm tra tên cột, số dòng, thứ tự sắp xếp.
  - `f1_refundsTableConstraints`: chạy `f1_refunds.sql` trên H2, kiểm chứng chèn hợp lệ (giá trị mặc định `PENDING`, `created_at`) và xác nhận CSDL tự chặn dữ liệu sai (trùng `booking_id`, `booking_id` không tồn tại, `amount <= 0`, `status` lạ, `reason` NULL hoặc vượt 200 ký tự).
  - `f2_doanhThuTheoNgay`, `f3_phongNhieuSuat`: chạy các tệp SQL tầng Fresher trên H2 và kiểm tra số liệu, tên cột, thứ tự sắp xếp.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Cài đặt API khách hàng (Mục 4.2.4) gồm DTO, Service, Controller, Bean Validation và xử lý lỗi tập trung `GlobalExceptionHandler` | Gợi ý dùng `CreateCustomerRequest` với `@NotBlank`, `@Email`, `@Size`, `@Pattern` cho `phone` (`^(03\|05\|07\|08\|09)[0-9]{8}$`) và `memberLevel` (`^(STANDARD\|GOLD)$`); thêm `BadRequestException`, `DuplicateException` và các handler trong `GlobalExceptionHandler` | Giữ thiết kế tách lớp đúng mẫu `movie` và dùng `@Pattern` cho `memberLevel` để trả đúng `400 VALIDATION_FAILED` kèm `details`; kiểm chứng toàn bộ bằng `CustomerApiTest` (9 test đều chạy xanh) |
| 2 | Viết test tự động kiểm chứng API khách hàng và toàn bộ 6 tệp SQL (I1–I3, F1–F3) trên H2 chế độ MySQL | Gợi ý lớp `CustomerApiTest` dùng `MockMvc` + `@Sql` reset dữ liệu và `SqlQueriesTest` dùng `JdbcTemplate` thực thi từng tệp `.sql` | Giữ cấu trúc test; phát hiện và sửa 1 giá trị kỳ vọng tính nhẩm sai trong `SqlQueriesTest.f2_doanhThuTheoNgay` (`1705500` -> `1709500`) sau khi chạy `gradle test`; kết quả 20/20 test xanh và `bootJar` build thành công |
| 3 | Kiểm tra và cập nhật `bai_lam.md`, commit theo từng yêu cầu và push lên GitHub | Gợi ý tách commit theo từng mục của đề bài, loại trừ `debai.md` và các thư mục build/IDE | Giữ cách tách commit rõ ràng, kiểm tra `git status` và `git log` trước khi push |
