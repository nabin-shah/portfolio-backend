package com.nabin.portfolio.photography;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Entity representing a Photography portfolio image.
 */
@Entity
@Table(name = "photos")
@Data
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String cameraSettings; // e.g. "Sony A7V · 24-70mm f/2.8"

    private String imageUrl; // relative path: /uploads/photos/...

    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        this.uploadedAt = LocalDateTime.now();
    }
}
