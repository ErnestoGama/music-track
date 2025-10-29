package com.musictrack.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tracks", indexes = {
    @Index(name = "idx_isrc", columnList = "isrc", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String isrc;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String artistName;

    @Column(nullable = false)
    private String albumName;

    @Column(nullable = false)
    private String albumId;

    @Column(nullable = false)
    private Boolean isExplicit;

    @Column(nullable = false)
    private Integer playbackSeconds;

    @Column(columnDefinition = "BYTEA")
    private byte[] coverImage;

    @Column
    private String coverImageContentType;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}