package com.daivaras.movierating.exception;

/**
 * Thrown when a requested entity (movie or rating) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
