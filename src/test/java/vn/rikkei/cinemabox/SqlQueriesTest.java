package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@Sql(scripts = {"/schema.sql", "/data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class SqlQueriesTest {

    @Autowired
    private JdbcTemplate jdbc;

    private String readSql(String relativePath) throws Exception {
        return Files.readString(Path.of(relativePath));
    }

    @Test
    void i1_phimTuoiLon() throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList(readSql("sql/intern/i1_phim_tuoi_lon.sql"));
        assertEquals(3, rows.size());
        assertEquals(List.of("TITLE", "AGE_RATING", "DURATION_MIN"),
                rows.get(0).keySet().stream().map(String::toUpperCase).toList());
        assertEquals("T18", rows.get(0).get("AGE_RATING"));
        assertEquals("Ngôi Nhà Trong Sương", rows.get(0).get("TITLE"));
        assertEquals("Hành Tinh Cát Đỏ", rows.get(1).get("TITLE"));
        assertEquals("Mật Mã Biển Đông", rows.get(2).get("TITLE"));
    }

    @Test
    void i2_suatPhimHanhDong() throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList(readSql("sql/intern/i2_suat_phim_hanh_dong.sql"));
        assertEquals(7, rows.size());
        assertEquals(List.of("TITLE", "ROOM_NAME", "START_TIME"),
                rows.get(0).keySet().stream().map(String::toUpperCase).toList());
        assertEquals("Mật Mã Biển Đông", rows.get(0).get("TITLE"));
        assertEquals("Phòng 2", rows.get(0).get("ROOM_NAME"));
    }

    @Test
    void i3_veNgay05_12() throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList(readSql("sql/intern/i3_ve_ngay_05_12.sql"));
        assertEquals(8, rows.size());
        assertEquals(List.of("BOOKING_ID", "FULL_NAME", "TITLE", "START_TIME", "QUANTITY"),
                rows.get(0).keySet().stream().map(String::toUpperCase).toList());
        assertEquals(13L, ((Number) rows.get(0).get("BOOKING_ID")).longValue());
    }

    @Test
    void f1_refundsTableConstraints() throws Exception {
        jdbc.execute("DROP TABLE IF EXISTS refunds");
        jdbc.execute(readSql("sql/fresher/f1_refunds.sql"));

        // Valid insert using defaults for status and created_at
        jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (1, 100000, 'Khách đổi lịch')");
        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM refunds WHERE booking_id = 1");
        assertNotNull(row.get("ID"));
        assertEquals("PENDING", row.get("STATUS"));
        assertNotNull(row.get("CREATED_AT"));

        // Duplicate booking_id -> rejected
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (1, 50000, 'Trùng vé')"));

        // Non-existent booking_id -> rejected (FK)
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (9999, 50000, 'Không tồn tại')"));

        // amount <= 0 -> rejected (CHECK)
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (2, 0, 'Số tiền 0')"));
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (2, -100, 'Số tiền âm')"));

        // Invalid status -> rejected (CHECK)
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason, status) VALUES (2, 50000, 'Sai status', 'DONE')"));

        // NULL reason -> rejected (NOT NULL)
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (2, 50000, NULL)"));

        // reason > 200 chars -> rejected
        String tooLong = "a".repeat(201);
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO refunds (booking_id, amount, reason) VALUES (2, 50000, ?)", tooLong));

        jdbc.execute("DROP TABLE IF EXISTS refunds");
    }

    @Test
    void f2_doanhThuTheoNgay() throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList(readSql("sql/fresher/f2_doanh_thu_theo_ngay.sql"));
        assertEquals(3, rows.size());
        assertEquals(List.of("NGAY", "SO_LUOT_DAT", "DOANH_THU"),
                rows.get(0).keySet().stream().map(String::toUpperCase).toList());
        assertEquals("2026-12-04", rows.get(0).get("NGAY").toString());
        assertEquals(4L, ((Number) rows.get(0).get("SO_LUOT_DAT")).longValue());
        assertEquals(1331000L, ((Number) rows.get(0).get("DOANH_THU")).longValue());
        assertEquals("2026-12-05", rows.get(1).get("NGAY").toString());
        assertEquals(8L, ((Number) rows.get(1).get("SO_LUOT_DAT")).longValue());
        assertEquals(1709500L, ((Number) rows.get(1).get("DOANH_THU")).longValue());
        assertEquals("2026-12-06", rows.get(2).get("NGAY").toString());
        assertEquals(1L, ((Number) rows.get(2).get("SO_LUOT_DAT")).longValue());
        assertEquals(170000L, ((Number) rows.get(2).get("DOANH_THU")).longValue());
    }

    @Test
    void f3_phongNhieuSuat() throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList(readSql("sql/fresher/f3_phong_nhieu_suat.sql"));
        assertEquals(4, rows.size());
        assertEquals(List.of("ROOM_NAME", "SO_SUAT", "TONG_GHE_TRONG"),
                rows.get(0).keySet().stream().map(String::toUpperCase).toList());
        // Phòng 1: 4 suất (199 ghế), Phòng IMAX: 4 suất (148 ghế), Phòng 2: 3 suất (125 ghế), Phòng 3: 3 suất (80 ghế)
        assertEquals("Phòng 1", rows.get(0).get("ROOM_NAME"));
        assertEquals(4L, ((Number) rows.get(0).get("SO_SUAT")).longValue());
        assertEquals(199L, ((Number) rows.get(0).get("TONG_GHE_TRONG")).longValue());
        assertEquals("Phòng IMAX", rows.get(1).get("ROOM_NAME"));
        assertEquals(4L, ((Number) rows.get(1).get("SO_SUAT")).longValue());
        assertEquals(148L, ((Number) rows.get(1).get("TONG_GHE_TRONG")).longValue());
    }
}
