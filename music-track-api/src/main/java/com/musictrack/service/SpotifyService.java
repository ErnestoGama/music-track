package com.musictrack.service;

import com.musictrack.config.SpotifyConfig;
import com.musictrack.dto.spotify.SpotifyAlbumResponse;
import com.musictrack.dto.spotify.SpotifyTokenResponse;
import com.musictrack.dto.spotify.SpotifyTrackResponse;
import com.musictrack.exception.SpotifyApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URL;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpotifyService {

    private final SpotifyConfig spotifyConfig;
    private final RestTemplate restTemplate = new RestTemplate();
    
    private String accessToken;
    private Instant tokenExpiryTime;

    /**
     * Get access token using Client Credentials Flow
     */
    private synchronized String getAccessToken() {
        if (accessToken != null && tokenExpiryTime != null && Instant.now().isBefore(tokenExpiryTime)) {
            return accessToken;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            String auth = spotifyConfig.getClientId() + ":" + spotifyConfig.getClientSecret();
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "client_credentials");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<SpotifyTokenResponse> response = restTemplate.postForEntity(
                spotifyConfig.getAuthUrl(),
                request,
                SpotifyTokenResponse.class
            );

            if (response.getBody() != null) {
                accessToken = response.getBody().getAccessToken();
                // Set expiry time with 1 minute buffer
                tokenExpiryTime = Instant.now().plusSeconds(response.getBody().getExpiresIn() - 60);
                log.info("Successfully obtained Spotify access token");
                return accessToken;
            }

            throw new SpotifyApiException("Failed to obtain access token from Spotify");
        } catch (RestClientException e) {
            log.error("Error obtaining Spotify access token", e);
            throw new SpotifyApiException("Failed to authenticate with Spotify API", e);
        }
    }

    /**
     * Search for a track by ISRC
     */
    public SpotifyTrackResponse.TrackItem searchTrackByIsrc(String isrc) {
        try {
            String token = getAccessToken();
            String url = spotifyConfig.getBaseUrl() + "/search?q=isrc:" + isrc + "&type=track";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<SpotifyTrackResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                SpotifyTrackResponse.class
            );

            if (response.getBody() != null && 
                response.getBody().getTracks() != null && 
                !response.getBody().getTracks().getItems().isEmpty()) {
                
                log.info("Found track with ISRC: {}", isrc);
                return response.getBody().getTracks().getItems().get(0);
            }

            throw new SpotifyApiException("No track found with ISRC: " + isrc);
        } catch (RestClientException e) {
            log.error("Error searching for track with ISRC: {}", isrc, e);
            throw new SpotifyApiException("Failed to search track in Spotify API", e);
        }
    }

    /**
     * Get album details including cover images
     */
    public SpotifyAlbumResponse getAlbum(String albumId) {
        try {
            String token = getAccessToken();
            String url = spotifyConfig.getBaseUrl() + "/albums/" + albumId;

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<SpotifyAlbumResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                SpotifyAlbumResponse.class
            );

            if (response.getBody() != null) {
                log.info("Retrieved album details for ID: {}", albumId);
                return response.getBody();
            }

            throw new SpotifyApiException("No album found with ID: " + albumId);
        } catch (RestClientException e) {
            log.error("Error retrieving album with ID: {}", albumId, e);
            throw new SpotifyApiException("Failed to retrieve album from Spotify API", e);
        }
    }

    /**
     * Download image from URL
     */
    public byte[] downloadImage(String imageUrl) {
        try {
            log.info("Downloading image from: {}", imageUrl);
            URL url = new URL(imageUrl);
            return url.openStream().readAllBytes();
        } catch (IOException e) {
            log.error("Error downloading image from URL: {}", imageUrl, e);
            throw new SpotifyApiException("Failed to download cover image", e);
        }
    }

    /**
     * Get the best quality image (preferably 500x500 or closest)
     */
    public SpotifyAlbumResponse.Image selectBestImage(SpotifyAlbumResponse album) {
        if (album.getImages() == null || album.getImages().isEmpty()) {
            throw new SpotifyApiException("No images available for album: " + album.getId());
        }

        // Try to find 500x500 or closest
        return album.getImages().stream()
            .filter(img -> img.getHeight() != null && img.getHeight() >= 300)
            .findFirst()
            .orElse(album.getImages().get(0));
    }
}