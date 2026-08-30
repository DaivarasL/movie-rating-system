package com.daivaras.movierating.dto;

/**
 * Read-only representation of a rating.
 */
public class RatingResponse {

    private Long id;
    private Long movieId;
    private String reviewerName;
    private Integer score;
    private String comment;

    public RatingResponse() {
    }

    public RatingResponse(Long id, Long movieId, String reviewerName, Integer score, String comment) {
        this.id = id;
        this.movieId = movieId;
        this.reviewerName = reviewerName;
        this.score = score;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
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
