package vn.rikkei.cinemabox.common;

/** Suất chiếu không còn đủ số ghế được yêu cầu. */
public class NotEnoughSeatsException extends RuntimeException {

    public NotEnoughSeatsException(String message) {
        super(message);
    }
}