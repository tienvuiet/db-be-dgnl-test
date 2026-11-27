package vn.rikkei.cinemabox.common;

/** Thao tác không phù hợp với trạng thái hiện tại của bản ghi. */
public class InvalidStateException extends RuntimeException {

    public InvalidStateException(String message) {
        super(message);
    }
}