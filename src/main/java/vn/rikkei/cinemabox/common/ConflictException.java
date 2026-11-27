package vn.rikkei.cinemabox.common;

/** Dữ liệu mới xung đột với dữ liệu đã tồn tại. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}