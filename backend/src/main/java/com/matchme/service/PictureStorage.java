package com.matchme.service;

import com.matchme.exception.ValidationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// Keeps the uploaded profile pictures in the uploads folder.
@Service
public class PictureStorage {

    // The names we create: user id, a short random part and the extension.
    private static final Pattern FILE_NAME = Pattern.compile("\\d+-[0-9a-f]{8}\\.(jpg|png|webp)");

    private final Path dir;

    public PictureStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.dir = Path.of(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Saves the picture and returns the file name. A bad file gives a 400 error.
    public String save(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("file", "Choose a picture to upload");
        }
        try {
            byte[] bytes = file.getBytes();
            String extension = extensionOf(bytes);
            if (extension == null) {
                throw new ValidationException("file", "Only JPEG, PNG and WebP pictures are allowed");
            }
            String name = userId + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;
            Files.write(dir.resolve(name), bytes);
            return name;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Removes a picture from the folder. Does nothing if it is not there.
    public void delete(String fileName) {
        if (fileName == null || !FILE_NAME.matcher(fileName).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(dir.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // The path of a stored picture, or empty if the name is not one of ours or the file is gone.
    public Optional<Path> find(String fileName) {
        if (fileName == null || !FILE_NAME.matcher(fileName).matches()) {
            return Optional.empty();
        }
        Path path = dir.resolve(fileName).normalize();
        if (!path.startsWith(dir) || !Files.isRegularFile(path)) {
            return Optional.empty();
        }
        return Optional.of(path);
    }

    // The type is read from the first bytes of the file, not from the name or the
    // Content-Type the client sends, because those can be faked.
    private static String extensionOf(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }
}