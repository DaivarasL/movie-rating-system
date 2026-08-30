package com.daivaras.movierating.controller;

import com.daivaras.movierating.dto.MovieRequest;
import com.daivaras.movierating.dto.RatingRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack integration tests for the Rating REST API, covering the interaction between
 * {@code RatingController}, {@code RatingService}, {@code MovieService} and the persistence layer.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RatingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createMovie(String title) throws Exception {
        MovieRequest movieRequest = new MovieRequest(title, "Drama", 2020, "Some Director");
        String body = mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movieRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void addRatingAndRecomputeAverage_endToEnd() throws Exception {
        long movieId = createMovie("Rating Test Movie");

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RatingRequest("Alice", 5, "Loved it"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewerName").value("Alice"));

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RatingRequest("Bob", 3, "It was okay"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/movies/{movieId}/ratings", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/movies/{movieId}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageScore").value(4.0))
                .andExpect(jsonPath("$.ratingCount").value(2));
    }

    @Test
    void addRating_withInvalidScore_returnsBadRequest() throws Exception {
        long movieId = createMovie("Invalid Score Movie");

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RatingRequest("Alice", 10, "Too high"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addRating_forMissingMovie_returns404() throws Exception {
        mockMvc.perform(post("/api/movies/{movieId}/ratings", 987654L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RatingRequest("Alice", 4, "Nice"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteRating_removesIt() throws Exception {
        long movieId = createMovie("Delete Rating Movie");
        String body = mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RatingRequest("Alice", 5, "Great"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long ratingId = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(delete("/api/movies/{movieId}/ratings/{ratingId}", movieId, ratingId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/{movieId}/ratings", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
