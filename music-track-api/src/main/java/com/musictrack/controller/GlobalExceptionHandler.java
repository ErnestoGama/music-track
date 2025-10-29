package com.musictrack.controller;

import com.musictrack.exception.SpotifyApiException;
import com.musictrack.exception.TrackAlreadyExistsException;
import com.musictrack.exception.TrackNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(TrackNotFoundException.class)
    public ResponseEntity<Object> handleTrackNotFoundException(
        TrackNotFoundException ex, WebRequest request
    ) {
        log.error("Track not found: {}", ex.getMessage());
        return buildErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(TrackAlreadyExistsException.class)
    public ResponseEntity<Object> handleTrackAlreadyExistsException(
        TrackAlreadyExistsException ex, WebRequest request
    ) {
        log.error("Track already exists: {}", ex.getMessage());
        return buildErrorResponse(ex.getMessage(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(SpotifyApiException.class)
    public ResponseEntity<Object> handleSpotifyApiException(
        SpotifyApiException ex, WebRequest request
    ) {
        log.error("Spotify API error: {}", ex.getMessage(), ex);
        return buildErrorResponse(
            "Error communicating with Spotify API: " + ex.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGlobalException(
        Exception ex, WebRequest request
    ) {
        log.error("Unexpected error occurred", ex);
        return buildErrorResponse(
            "An unexpected error occurred: " + ex.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            request
        );
    }

    private ResponseEntity<Object> buildErrorResponse(
        String message, HttpStatus status, WebRequest request
    ) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, status);
    }
}