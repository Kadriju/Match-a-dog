package com.matchme.controller;

import com.matchme.dto.PictureResponse;
import com.matchme.exception.NotFoundException;
import com.matchme.service.PictureService;
import com.matchme.service.PictureStorage;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class PictureController {

    private final PictureService pictureService;
    private final PictureStorage storage;

    public PictureController(PictureService pictureService, PictureStorage storage) {
        this.pictureService = pictureService;
        this.storage = storage;
    }

    @PutMapping("/me/picture")
    public PictureResponse upload(@AuthenticationPrincipal Jwt jwt,
                                  @RequestParam(value = "file", required = false) MultipartFile file) {
        return new PictureResponse(pictureService.upload(Long.valueOf(jwt.getSubject()), file));
    }

    @DeleteMapping("/me/picture")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt) {
        pictureService.remove(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/pictures/{fileName:.+}")
    public ResponseEntity<Resource> picture(@PathVariable String fileName) {
        Path path = storage.find(fileName).orElseThrow(NotFoundException::new);
        MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG
                : fileName.endsWith(".webp") ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(path));
    }
}