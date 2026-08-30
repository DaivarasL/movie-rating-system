package com.daivaras.movierating.service;

import com.daivaras.movierating.domain.Movie;
import com.daivaras.movierating.domain.Rating;
import com.daivaras.movierating.dto.MovieRequest;
import com.daivaras.movierating.dto.MovieResponse;
import com.daivaras.movierating.exception.ResourceNotFoundException;
import com.daivaras.movierating.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link MovieService}, exercising business logic in isolation with a mocked repository.
 */
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Sci-Fi", 2010, "Christopher Nolan");
        movie.setId(1L);
    }

    @Test
    void createMovie_savesAndReturnsMovieResponse() {
        MovieRequest request = new MovieRequest("Inception", "Sci-Fi", 2010, "Christopher Nolan");
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        MovieResponse response = movieService.createMovie(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Inception");
        assertThat(response.getAverageScore()).isZero();
        assertThat(response.getRatingCount()).isZero();

        ArgumentCaptor<Movie> captor = ArgumentCaptor.forClass(Movie.class);
        verify(movieRepository).save(captor.capture());
        assertThat(captor.getValue().getDirector()).isEqualTo("Christopher Nolan");
    }

    @Test
    void getAllMovies_returnsMappedResponses() {
        movie.addRating(new Rating(movie, "Alice", 5, "Great!"));
        movie.addRating(new Rating(movie, "Bob", 3, "Okay"));
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        List<MovieResponse> responses = movieService.getAllMovies();

        assertThat(responses).hasSize(1);
        MovieResponse response = responses.get(0);
        assertThat(response.getRatingCount()).isEqualTo(2);
        assertThat(response.getAverageScore()).isEqualTo(4.0);
    }

    @Test
    void getMovieById_whenFound_returnsResponse() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        MovieResponse response = movieService.getMovieById(1L);

        assertThat(response.getTitle()).isEqualTo("Inception");
    }

    @Test
    void getMovieById_whenNotFound_throwsException() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.getMovieById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void searchMovies_byTitle_delegatesToRepository() {
        when(movieRepository.findByTitleContainingIgnoreCase("incep")).thenReturn(List.of(movie));

        List<MovieResponse> responses = movieService.searchMovies("incep", null);

        assertThat(responses).hasSize(1);
        verify(movieRepository).findByTitleContainingIgnoreCase("incep");
        verify(movieRepository, never()).findAll();
    }

    @Test
    void searchMovies_byGenre_delegatesToRepository() {
        when(movieRepository.findByGenreIgnoreCase("Sci-Fi")).thenReturn(List.of(movie));

        List<MovieResponse> responses = movieService.searchMovies(null, "Sci-Fi");

        assertThat(responses).hasSize(1);
        verify(movieRepository).findByGenreIgnoreCase("Sci-Fi");
    }

    @Test
    void searchMovies_withoutFilters_returnsAllMovies() {
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        List<MovieResponse> responses = movieService.searchMovies(null, null);

        assertThat(responses).hasSize(1);
        verify(movieRepository).findAll();
    }

    @Test
    void updateMovie_whenFound_updatesFields() {
        MovieRequest request = new MovieRequest("Inception (Updated)", "Sci-Fi", 2011, "C. Nolan");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MovieResponse response = movieService.updateMovie(1L, request);

        assertThat(response.getTitle()).isEqualTo("Inception (Updated)");
        assertThat(response.getReleaseYear()).isEqualTo(2011);
    }

    @Test
    void updateMovie_whenNotFound_throwsException() {
        when(movieRepository.findById(anyLong())).thenReturn(Optional.empty());
        MovieRequest request = new MovieRequest("X", "Y", 2000, "Z");

        assertThatThrownBy(() -> movieService.updateMovie(42L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteMovie_whenExists_deletesIt() {
        when(movieRepository.existsById(1L)).thenReturn(true);

        movieService.deleteMovie(1L);

        verify(movieRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteMovie_whenNotExists_throwsException() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> movieService.deleteMovie(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(movieRepository, never()).deleteById(anyLong());
    }
}
