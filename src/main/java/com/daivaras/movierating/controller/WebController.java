package com.daivaras.movierating.controller;

import com.daivaras.movierating.dto.MovieRequest;
import com.daivaras.movierating.dto.RatingRequest;
import com.daivaras.movierating.service.MovieService;
import com.daivaras.movierating.service.RatingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Server-rendered UI for browsing movies and submitting ratings, backed by Thymeleaf templates.
 */
@Controller
public class WebController {

    private final MovieService movieService;
    private final RatingService ratingService;

    public WebController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService;
        this.ratingService = ratingService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String title,
                        @RequestParam(required = false) String genre,
                        Model model) {
        model.addAttribute("movies", movieService.searchMovies(title, genre));
        model.addAttribute("movieRequest", new MovieRequest());
        return "index";
    }

    @PostMapping("/movies")
    public String createMovie(@ModelAttribute MovieRequest movieRequest) {
        movieService.createMovie(movieRequest);
        return "redirect:/";
    }

    @GetMapping("/movies/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        model.addAttribute("movie", movieService.getMovieById(id));
        model.addAttribute("ratings", ratingService.getRatingsForMovie(id));
        model.addAttribute("ratingRequest", new RatingRequest());
        return "movie-details";
    }

    @PostMapping("/movies/{id}/ratings")
    public String addRating(@PathVariable Long id, @ModelAttribute RatingRequest ratingRequest) {
        ratingService.addRating(id, ratingRequest);
        return "redirect:/movies/" + id;
    }

    @PostMapping("/movies/{id}/delete")
    public String deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return "redirect:/";
    }
}
