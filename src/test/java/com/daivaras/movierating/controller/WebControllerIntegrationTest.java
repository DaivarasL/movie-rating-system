package com.daivaras.movierating.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Integration tests for the server-rendered Thymeleaf UI ({@link WebController}).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void home_rendersMovieListPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Movie Rating System")));
    }

    @Test
    void createMovie_viaForm_redirectsHome() throws Exception {
        mockMvc.perform(post("/movies")
                        .param("title", "Form Movie")
                        .param("genre", "Comedy")
                        .param("releaseYear", "2015")
                        .param("director", "Someone"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void movieDetails_forMissingMovie_returnsNotFound() throws Exception {
        mockMvc.perform(get("/movies/{id}", 9999999L))
                .andExpect(status().isNotFound());
    }
}
