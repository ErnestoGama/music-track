package com.musictrack.dto.spotify;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpotifyTrackResponse {
    private Tracks tracks;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Tracks {
        private List<TrackItem> items;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TrackItem {
        private String name;
        private Album album;
        private List<Artist> artists;
        private Boolean explicit;
        
        @JsonProperty("duration_ms")
        private Integer durationMs;

        @JsonProperty("external_ids")
        private ExternalIds externalIds;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Album {
        private String id;
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Artist {
        private String name;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExternalIds {
        private String isrc;
    }
}