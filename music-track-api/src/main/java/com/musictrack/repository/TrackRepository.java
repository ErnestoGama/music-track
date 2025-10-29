package com.musictrack.repository;

import com.musictrack.entity.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrackRepository extends JpaRepository<Track, Long> {
    
    Optional<Track> findByIsrc(String isrc);
    
    boolean existsByIsrc(String isrc);
}