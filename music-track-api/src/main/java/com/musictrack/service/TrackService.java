package com.musictrack.service;

import com.musictrack.dto.TrackMetadataResponse;
import com.musictrack.dto.spotify.SpotifyAlbumResponse;
import com.musictrack.dto.spotify.SpotifyTrackResponse;
import com.musictrack.entity.Track;
import com.musictrack.exception.TrackAlreadyExistsException;
import com.musictrack.exception.TrackNotFoundException;
import com.musictrack.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackService {

    private final TrackRepository trackRepository;
    private final SpotifyService spotifyService;

    /**
     * Create a track by fetching metadata from Spotify API
     */
    @Transactional
    public TrackMetadataResponse createTrack(String isrc) {
        log.info("Creating track with ISRC: {}", isrc);

        // Check if track already exists
        if (trackRepository.existsByIsrc(isrc)) {
            log.warn("Track with ISRC {} already exists", isrc);
            throw new TrackAlreadyExistsException("Track with ISRC " + isrc + " already exists");
        }

        // Fetch track metadata from Spotify
        SpotifyTrackResponse.TrackItem trackItem = spotifyService.searchTrackByIsrc(isrc);

        // Extract artist name (use first artist)
        String artistName = trackItem.getArtists().isEmpty() 
            ? "Unknown Artist" 
            : trackItem.getArtists().get(0).getName();

        // Convert duration from milliseconds to seconds
        Integer playbackSeconds = trackItem.getDurationMs() != null 
            ? trackItem.getDurationMs() / 1000 
            : 0;

        // Fetch album and download cover image
        SpotifyAlbumResponse album = spotifyService.getAlbum(trackItem.getAlbum().getId());
        SpotifyAlbumResponse.Image bestImage = spotifyService.selectBestImage(album);
        byte[] coverImageData = spotifyService.downloadImage(bestImage.getUrl());

        // Build and save track entity
        Track track = Track.builder()
            .isrc(isrc)
            .name(trackItem.getName())
            .artistName(artistName)
            .albumName(trackItem.getAlbum().getName())
            .albumId(trackItem.getAlbum().getId())
            .isExplicit(trackItem.getExplicit())
            .playbackSeconds(playbackSeconds)
            .coverImage(coverImageData)
            .coverImageContentType("image/jpeg")
            .build();

        Track savedTrack = trackRepository.save(track);
        log.info("Successfully created track with ISRC: {}", isrc);

        return mapToMetadataResponse(savedTrack);
    }

    /**
     * Get track metadata by ISRC
     */
    @Transactional(readOnly = true)
    public TrackMetadataResponse getTrackMetadata(String isrc) {
        log.info("Retrieving track metadata for ISRC: {}", isrc);
        
        Track track = trackRepository.findByIsrc(isrc)
            .orElseThrow(() -> new TrackNotFoundException("Track not found with ISRC: " + isrc));

        return mapToMetadataResponse(track);
    }

    /**
     * Get track cover image by ISRC
     */
    @Transactional(readOnly = true)
    public byte[] getCoverImage(String isrc) {
        log.info("Retrieving cover image for ISRC: {}", isrc);
        
        Track track = trackRepository.findByIsrc(isrc)
            .orElseThrow(() -> new TrackNotFoundException("Track not found with ISRC: " + isrc));

        if (track.getCoverImage() == null) {
            throw new TrackNotFoundException("No cover image available for track with ISRC: " + isrc);
        }

        return track.getCoverImage();
    }

    /**
     * Map Track entity to TrackMetadataResponse DTO
     */
    private TrackMetadataResponse mapToMetadataResponse(Track track) {
        return TrackMetadataResponse.builder()
            .isrc(track.getIsrc())
            .name(track.getName())
            .artistName(track.getArtistName())
            .albumName(track.getAlbumName())
            .albumId(track.getAlbumId())
            .isExplicit(track.getIsExplicit())
            .playbackSeconds(track.getPlaybackSeconds())
            .build();
    }
}