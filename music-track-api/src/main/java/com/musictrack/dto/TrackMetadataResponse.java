package com.musictrack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackMetadataResponse {
    private String isrc;
    private String name;
    private String artistName;
    private String albumName;
    private String albumId;
    private Boolean isExplicit;
    private Integer playbackSeconds;
}