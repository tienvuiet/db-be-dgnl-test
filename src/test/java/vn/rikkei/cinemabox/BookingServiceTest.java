package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.booking.BookingResponse;
import vn.rikkei.cinemabox.booking.BookingService;
import vn.rikkei.cinemabox.booking.CreateBookingRequest;
import vn.rikkei.cinemabox.common.NotEnoughSeatsException;
import vn.rikkei.cinemabox.payment.PaymentFailedException;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Test
    void datVeGold_duocGiamMuoiPhanTram() {
        Showtime before = showtimeRepository.findById(9L).orElseThrow();
        int seatsBefore = before.getAvailableSeats();

        BookingResponse result = bookingService.create(new CreateBookingRequest(3L, 9L, 2));

        assertEquals(144000L, result.totalAmount());
        assertEquals("CONFIRMED", result.status());
        assertNotNull(result.paymentRef());
        assertEquals(seatsBefore - 2,
                showtimeRepository.findById(9L).orElseThrow().getAvailableSeats());
    }

    @Test
    void thanhToanBiTuChoi_rollbackGheVaKhongTaoBooking() {
        int seatsBefore = showtimeRepository.findById(11L).orElseThrow().getAvailableSeats();
        long bookingsBefore = bookingRepository.count();

        assertThrows(PaymentFailedException.class,
                () -> bookingService.create(new CreateBookingRequest(2L, 11L, 10)));

        assertEquals(seatsBefore,
                showtimeRepository.findById(11L).orElseThrow().getAvailableSeats());
        assertEquals(bookingsBefore, bookingRepository.count());
    }

    @Test
    void huyVe_traLaiGheVaChuyenCancelled() {
        int seatsBefore = showtimeRepository.findById(6L).orElseThrow().getAvailableSeats();
        BookingResponse created = bookingService.create(new CreateBookingRequest(2L, 6L, 1));

        BookingResponse cancelled = bookingService.cancel(created.id());

        assertEquals("CANCELLED", cancelled.status());
        assertEquals(seatsBefore,
                showtimeRepository.findById(6L).orElseThrow().getAvailableSeats());
    }

    @Test
    void nhieuLuongCungDat_khongBanVuotVaKhongTuChoiNham() throws Exception {
        Showtime showtime = showtimeRepository.findById(7L).orElseThrow();
        showtime.setAvailableSeats(5);
        showtimeRepository.saveAndFlush(showtime);

        int requestCount = 10;
        ExecutorService pool = Executors.newFixedThreadPool(requestCount);
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger notEnoughSeats = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < requestCount; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    bookingService.create(new CreateBookingRequest(2L, 7L, 1));
                    success.incrementAndGet();
                } catch (NotEnoughSeatsException ex) {
                    notEnoughSeats.incrementAndGet();
                }
                return null;
            }));
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        for (Future<?> future : futures) {
            future.get(15, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertEquals(5, success.get());
        assertEquals(5, notEnoughSeats.get());
        assertEquals(0, showtimeRepository.findById(7L).orElseThrow().getAvailableSeats());
    }
}