package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class SqlSolutionsTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void cacCauSelectTraVeDungCotVaDieuKienChinh() throws Exception {
        List<Map<String, Object>> i1 = query("sql/intern/i1_phim_hanh_dong.sql");
        assertEquals(List.of("TITLE", "RELEASE_DATE"), List.copyOf(i1.get(0).keySet()));
        assertEquals("Cuộc Đua Cuối Cùng", i1.get(0).get("TITLE"));

        List<Map<String, Object>> i2 = query("sql/intern/i2_suat_chieu_05_12.sql");
        assertEquals(List.of("TITLE", "ROOM_NAME", "START_TIME", "AVAILABLE_SEATS"),
                List.copyOf(i2.get(0).keySet()));
        assertEquals(6, i2.size());

        List<Map<String, Object>> i3 = query("sql/intern/i3_ve_cua_khach.sql");
        assertEquals(List.of("BOOKING_ID", "TITLE", "START_TIME", "QUANTITY", "TOTAL_AMOUNT"),
                List.copyOf(i3.get(0).keySet()));
        assertEquals(3, i3.size());

        List<Map<String, Object>> f2 = query("sql/fresher/f2_doanh_thu_theo_phim.sql");
        assertEquals(List.of("TITLE", "SO_VE", "DOANH_THU"), List.copyOf(f2.get(0).keySet()));
        assertEquals(10, f2.size());

        List<Map<String, Object>> f3 = query("sql/fresher/f3_khach_chi_tieu_cao.sql");
        assertEquals(List.of("FULL_NAME", "EMAIL", "SO_LAN_DAT", "TONG_CHI_TIEU"),
                List.copyOf(f3.get(0).keySet()));
    }

    @Test
    void bangReviewsTuChanDuLieuSai() throws Exception {
        jdbcTemplate.execute("DROP TABLE IF EXISTS reviews");
        jdbcTemplate.execute(readSql("sql/fresher/f1_reviews.sql"));

        jdbcTemplate.update("INSERT INTO reviews(customer_id, movie_id, rating, content) VALUES (1, 1, 5, 'Hay')");
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews", Integer.class);
        assertEquals(1, count);

        assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("INSERT INTO reviews(customer_id, movie_id, rating) VALUES (1, 2, 0)"));
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("INSERT INTO reviews(customer_id, movie_id, rating) VALUES (1, 1, 4)"));
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("INSERT INTO reviews(customer_id, movie_id, rating) VALUES (9999, 1, 4)"));
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update(
                        "INSERT INTO reviews(customer_id, movie_id, rating, content) VALUES (2, 2, 4, ?)",
                        "x".repeat(501)));
    }

    @Test
    void coSoDuLieuTuChanSoGheAm() {
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("UPDATE showtimes SET available_seats = -1 WHERE id = 1"));
    }

    private List<Map<String, Object>> query(String relativePath) throws Exception {
        return jdbcTemplate.queryForList(readSql(relativePath));
    }

    private String readSql(String relativePath) throws Exception {
        return Files.readString(Path.of(relativePath));
    }
}