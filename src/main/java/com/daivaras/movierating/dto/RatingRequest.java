package com.daivaras.movierating.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Payload used to submit a new {@link com.daivaras.movierating.domain.Rating} for a movie.
 */
public class RatingRequest {

    @NotBlank(message = "Reviewer name is required")
    private String reviewerName;

    @NotNull(message = "Score is required")
    @Min(value = 1, message = "Score must be between 1 and 5")
    @Max(value = 5, message = "Score must be between 1 and 5")
    private Integer score;

    private String comment;

    public RatingRequest() {
    }

    public RatingRequest(String reviewerName, Integer score, String comment) {
        this.reviewerName = reviewerName;
        this.score = score;
        this.comment = comment;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
