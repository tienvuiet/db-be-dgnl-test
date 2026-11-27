# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [x] Endpoint GET /api/showtimes/{id}
- [x] F1  - [x] F2  - [x] F3  - [x] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có): Đây là bài luyện tập; toàn bộ yêu cầu đã được hoàn thiện và kiểm tra lại ở Pha 2 với AI.

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Tôi dùng khoá bi quan `PESSIMISTIC_WRITE` khi đọc suất chiếu để mỗi thời điểm chỉ một
transaction được kiểm tra và cập nhật số ghế của cùng suất chiếu. Khoá được giữ từ lúc
kiểm tra ghế đến khi thanh toán, lưu vé và trừ ghế hoàn tất, vì vậy request sau luôn đọc
được số ghế mới nhất và không bị từ chối nhầm. Giải pháp được kiểm chứng bằng test nhiều
luồng cùng đặt 10 yêu cầu vào suất chỉ còn 5 ghế: đúng 5 yêu cầu thành công, ghế còn 0.

### Cách bạn hoàn tác khi thanh toán lỗi

Toàn bộ quy trình đặt vé chạy trong một phương thức `@Transactional`. Khi
`PaymentGateway.charge` ném `PaymentFailedException` (runtime exception), Spring rollback
transaction nên thay đổi số ghế và booking của lần đặt đều không được ghi. Test
`thanhToanBiTuChoi_rollbackGheVaKhongTaoBooking` kiểm tra cả số ghế và tổng số booking
đều giữ nguyên.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `CustomerApiTest`: tạo khách và đọc lại; validation có details; email trùng; phân trang,
  trang vượt quá và tham số sai; JSON hỏng trả `BAD_REQUEST`.
- `BookingApiTest`: quantity sai; không đủ ghế; thanh toán lỗi và đúng mã lỗi HTTP/API.
- `BookingServiceTest`: giảm 10% cho GOLD; rollback khi thanh toán lỗi; huỷ vé trả ghế;
  nhiều luồng cùng đặt không bán vượt và không từ chối nhầm.
- `SqlSolutionsTest`: chạy các câu SQL, kiểm tra tên cột/kết quả chính và chứng minh bảng
  `reviews` tự chặn rating sai, khoá ngoại sai và đánh giá trùng.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Hoàn thiện SQL và API theo toàn bộ đề | Dùng DTO, service, validation và exception handler tập trung | Giữ vì đúng cấu trúc API mẫu; kiểm chứng bằng MockMvc và test SQL |
| 2 | Chống bán vượt ghế khi đặt đồng thời | Khoá bi quan dòng suất chiếu trong transaction | Giữ; test 10 luồng/5 ghế chạy xanh, đúng 5 vé được bán |
| 3 | Hoàn tác khi thanh toán lỗi và huỷ vé | Để runtime exception rollback transaction; API huỷ dùng lock và trả lại ghế | Giữ sau khi test xác nhận ghế/booking không đổi khi lỗi và ghế được trả khi huỷ |
