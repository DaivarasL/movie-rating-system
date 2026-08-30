package com.daivaras.movierating.service;

import com.daivaras.movierating.domain.Movie;
import com.daivaras.movierating.domain.Rating;
import com.daivaras.movierating.dto.RatingRequest;
import com.daivaras.movierating.dto.RatingResponse;
import com.daivaras.movierating.exception.ResourceNotFoundException;
import com.daivaras.movierating.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RatingService}, exercising business logic in isolation with mocked collaborators.
 */
@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieService movieService;

    @InjectMocks
    private RatingService ratingService;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie("The Matrix", "Sci-Fi", 1999, "Wachowski");
        movie.setId(1L);
    }

    @Test
    void addRating_whenMovieExists_savesAndReturnsResponse() {
        RatingRequest request = new RatingRequest("Alice", 5, "Loved it!");
        Rating saved = new Rating(movie, "Alice", 5, "Loved it!");
        saved.setId(10L);

        when(movieService.findMovieOrThrow(1L)).thenReturn(movie);
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        RatingResponse response = ratingService.addRating(1L, request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getMovieId()).isEqualTo(1L);
        assertThat(response.getScore()).isEqualTo(5);
        assertThat(response.getReviewerName()).isEqualTo("Alice");
    }

    @Test
    void addRating_whenMovieMissing_propagatesException() {
        RatingRequest request = new RatingRequest("Alice", 5, "Loved it!");
        when(movieService.findMovieOrThrow(99L))
                .thenThrow(new ResourceNotFoundException("Movie not found with id: 99"));

        assertThatThrownBy(() -> ratingService.addRating(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void getRatingsForMovie_whenMovieExists_returnsMappedRatings() {
        Rating rating = new Rating(movie, "Bob", 4, "Good");
        rating.setId(5L);
        when(movieService.findMovieOrThrow(1L)).thenReturn(movie);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(rating));

        List<RatingResponse> responses = ratingService.getRatingsForMovie(1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getReviewerName()).isEqualTo("Bob");
    }

    @Test
    void getRatingsForMovie_whenMovieMissing_propagatesException() {
        when(movieService.findMovieOrThrow(99L))
                .thenThrow(new ResourceNotFoundException("Movie not found with id: 99"));

        assertThatThrownBy(() -> ratingService.getRatingsForMovie(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    void deleteRating_whenExists_deletesIt() {
        when(ratingRepository.existsById(5L)).thenReturn(true);

        ratingService.deleteRating(5L);

        verify(ratingRepository, times(1)).deleteById(5L);
    }

    @Test
    void deleteRating_whenNotExists_throwsException() {
        when(ratingRepository.existsById(77L)).thenReturn(false);

        assertThatThrownBy(() -> ratingService.deleteRating(77L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(ratingRepository, never()).deleteById(anyLong());
    }
}
