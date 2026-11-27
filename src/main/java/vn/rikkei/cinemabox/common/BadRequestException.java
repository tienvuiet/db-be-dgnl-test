package vn.rikkei.cinemabox.common;

/** Đầu vào request không hợp lệ nhưng không thuộc lỗi Bean Validation của body. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}