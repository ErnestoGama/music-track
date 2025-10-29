package com.musictrack.controller;

import com.musictrack.dto.TrackMetadataResponse;
import com.musictrack.service.TrackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/codechallenge")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Track API", description = "API for managing music track metadata")
@SecurityRequirement(name = "basicAuth")
public class TrackController {

    private final TrackService trackService;

    @PostMapping("/createTrack")
    @Operation(
        summary = "Create a new track",
        description = "Fetches track metadata from Spotify API and stores it in the database"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Track created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = TrackMetadataResponse.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Invalid ISRC provided"),
        @ApiResponse(responseCode = "409", description = "Track already exists"),
        @ApiResponse(responseCode = "500", description = "Internal server error or Spotify API error")
    })
    public ResponseEntity<TrackMetadataResponse> createTrack(
        @Parameter(description = "International Standard Recording Code", required = true, example = "USMC18620549")
        @RequestParam("isrc") @NotBlank String isrc
    ) {
        log.info("POST /codechallenge/createTrack - ISRC: {}", isrc);
        TrackMetadataResponse response = trackService.createTrack(isrc.trim().toUpperCase());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/getTrackMetadata")
    @Operation(
        summary = "Get track metadata",
        description = "Retrieves previously stored track metadata by ISRC"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Track metadata retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = TrackMetadataResponse.class)
            )
        ),
        @ApiResponse(responseCode = "404", description = "Track not found"),
        @ApiResponse(responseCode = "400", description = "Invalid ISRC provided")
    })
    public ResponseEntity<TrackMetadataResponse> getTrackMetadata(
        @Parameter(description = "International Standard Recording Code", required = true, example = "USMC18620549")
        @RequestParam("isrc") @NotBlank String isrc
    ) {
        log.info("GET /codechallenge/getTrackMetadata - ISRC: {}", isrc);
        TrackMetadataResponse response = trackService.getTrackMetadata(isrc.trim().toUpperCase());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getCover")
    @Operation(
        summary = "Get track cover image",
        description = "Downloads the previously stored cover image for a track"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Cover image retrieved successfully",
            content = @Content(mediaType = "image/jpeg")
        ),
        @ApiResponse(responseCode = "404", description = "Track or cover image not found"),
        @ApiResponse(responseCode = "400", description = "Invalid ISRC provided")
    })
    public ResponseEntity<byte[]> getCover(
        @Parameter(description = "International Standard Recording Code", required = true, example = "USMC18620549")
        @RequestParam("isrc") @NotBlank String isrc
    ) {
        log.info("GET /codechallenge/getCover - ISRC: {}", isrc);
        byte[] coverImage = trackService.getCoverImage(isrc.trim().toUpperCase());
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentLength(coverImage.length);
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(coverImage);
    }
}