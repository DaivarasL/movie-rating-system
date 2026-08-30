package com.daivaras.movierating.service;

import com.daivaras.movierating.domain.Movie;
import com.daivaras.movierating.domain.Rating;
import com.daivaras.movierating.dto.MovieRequest;
import com.daivaras.movierating.dto.MovieResponse;
import com.daivaras.movierating.exception.ResourceNotFoundException;
import com.daivaras.movierating.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Encapsulates the business logic for creating, reading, updating and deleting movies,
 * including calculation of aggregated rating statistics.
 */
@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        Movie movie = new Movie(request.getTitle(), request.getGenre(), request.getReleaseYear(),
                request.getDirector());
        Movie saved = movieRepository.save(movie);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        Movie movie = findMovieOrThrow(id);
        return toResponse(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> searchMovies(String title, String genre) {
        if (title != null && !title.isBlank()) {
            return movieRepository.findByTitleContainingIgnoreCase(title).stream()
                    .map(this::toResponse)
                    .toList();
        }
        if (genre != null && !genre.isBlank()) {
            return movieRepository.findByGenreIgnoreCase(genre).stream()
                    .map(this::toResponse)
                    .toList();
        }
        return getAllMovies();
    }

    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = findMovieOrThrow(id);
        movie.setTitle(request.getTitle());
        movie.setGenre(request.getGenre());
        movie.setReleaseYear(request.getReleaseYear());
        movie.setDirector(request.getDirector());
        return toResponse(movieRepository.save(movie));
    }

    @Transactional
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }

    Movie findMovieOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
    }

    private MovieResponse toResponse(Movie movie) {
        List<Rating> ratings = movie.getRatings();
        double average = ratings.isEmpty()
                ? 0.0
                : ratings.stream().mapToInt(Rating::getScore).average().orElse(0.0);
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getReleaseYear(),
                movie.getDirector(),
                Math.round(average * 10.0) / 10.0,
                ratings.size());
    }
}
