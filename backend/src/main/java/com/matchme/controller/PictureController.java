package com.matchme.controller;

import com.matchme.dto.PictureResponse;
import com.matchme.exception.NotFoundException;
import com.matchme.service.PictureService;
import com.matchme.service.PictureStorage;
import com.matchme.entity.AppUser;
import com.matchme.repository.AppUserRepository;
import com.matchme.service.VisibilityService;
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
    private final AppUserRepository users;
    private final VisibilityService visibilityService;

    public PictureController(PictureService pictureService, PictureStorage storage,
                             AppUserRepository users, VisibilityService visibilityService) {
        this.pictureService = pictureService;
        this.storage = storage;
        this.users = users;
        this.visibilityService = visibilityService;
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
    public ResponseEntity<Resource> picture(@AuthenticationPrincipal Jwt jwt,
                                            @PathVariable String fileName) {
        // Same rule as for the profile: only the owner, or someone who may see the owner.
        // An unknown file and a hidden one give the same 404.
        AppUser owner = users.findByPictureUrl("/pictures/" + fileName)
                .orElseThrow(NotFoundException::new);
        visibilityService.requireVisible(Long.valueOf(jwt.getSubject()), owner.getId());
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