package vn.rikkei.cinemabox;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MovieShowtimeTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void returnsMovieShowtimesInAscendingStartTimeOrder() throws Exception {
        mvc.perform(get("/api/movies/1/showtimes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].roomName").value("Phòng IMAX"))
                .andExpect(jsonPath("$[0].startTime").value("2026-12-04T19:00:00"))
                .andExpect(jsonPath("$[0].price").value(120000))
                .andExpect(jsonPath("$[0].availableSeats").value(35))
                .andExpect(jsonPath("$[1].id").value(4))
                .andExpect(jsonPath("$[1].startTime").value("2026-12-05T14:00:00"));
    }

    @Test
    void returnsEmptyListWhenMovieHasNoShowtimes() throws Exception {
        mvc.perform(get("/api/movies/9/showtimes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void returnsNotFoundWhenMovieDoesNotExist() throws Exception {
        mvc.perform(get("/api/movies/9999/showtimes"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/movies/9999/showtimes"));
    }
}
