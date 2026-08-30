package com.daivaras.movierating.service;

import com.daivaras.movierating.domain.Movie;
import com.daivaras.movierating.domain.Rating;
import com.daivaras.movierating.dto.RatingRequest;
import com.daivaras.movierating.dto.RatingResponse;
import com.daivaras.movierating.exception.ResourceNotFoundException;
import com.daivaras.movierating.repository.RatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Encapsulates the business logic for submitting and retrieving ratings for movies.
 */
@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final MovieService movieService;

    public RatingService(RatingRepository ratingRepository, MovieService movieService) {
        this.ratingRepository = ratingRepository;
        this.movieService = movieService;
    }

    @Transactional
    public RatingResponse addRating(Long movieId, RatingRequest request) {
        Movie movie = movieService.findMovieOrThrow(movieId);
        Rating rating = new Rating(movie, request.getReviewerName(), request.getScore(), request.getComment());
        Rating saved = ratingRepository.save(rating);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsForMovie(Long movieId) {
        movieService.findMovieOrThrow(movieId);
        return ratingRepository.findByMovieId(movieId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deleteRating(Long ratingId) {
        if (!ratingRepository.existsById(ratingId)) {
            throw new ResourceNotFoundException("Rating not found with id: " + ratingId);
        }
        ratingRepository.deleteById(ratingId);
    }

    private RatingResponse toResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getMovie().getId(),
                rating.getReviewerName(),
                rating.getScore(),
                rating.getComment());
    }
}
