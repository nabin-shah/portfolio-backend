package com.nabin.portfolio.photography;

import com.nabin.portfolio.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controller for managing photography gallery and uploads.
 */
@RestController
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoRepository photoRepository;
    private final FileStorageService fileStorageService;

    /**
     * GET /api/photos
     * Publicly accessible endpoint to retrieve all photos.
     */
    @GetMapping("/api/photos")
    public ResponseEntity<List<Photo>> getAllPhotos() {
        return ResponseEntity.ok(photoRepository.findAllByOrderByUploadedAtDesc());
    }

    /**
     * POST /api/admin/photos
     * Admin-only endpoint to upload a new photo.
     * Consumes multipart/form-data.
     */
    @PostMapping("/api/admin/photos")
    public ResponseEntity<Photo> uploadPhoto(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("cameraSettings") String cameraSettings) {

        // Store physical file
        String fileUrl = fileStorageService.storeFile(file);

        // Save metadata to DB
        Photo photo = new Photo();
        photo.setTitle(title);
        photo.setCameraSettings(cameraSettings);
        photo.setImageUrl(fileUrl);
        
        Photo savedPhoto = photoRepository.save(photo);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedPhoto);
    }

    /**
     * DELETE /api/admin/photos/{id}
     * Admin-only endpoint to delete a photo.
     */
    @DeleteMapping("/api/admin/photos/{id}")
    public ResponseEntity<Void> deletePhoto(@PathVariable Long id) {
        Photo photo = photoRepository.findById(id).orElse(null);
        if (photo == null) {
            return ResponseEntity.notFound().build();
        }

        // Delete physical file
        fileStorageService.deleteFile(photo.getImageUrl());

        // Delete metadata
        photoRepository.delete(photo);

        return ResponseEntity.noContent().build();
    }
}
