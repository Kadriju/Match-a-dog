package com.matchme.service;

import com.matchme.entity.AppUser;
import com.matchme.exception.NotFoundException;
import com.matchme.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PictureService {

    private static final String URL_PREFIX = "/pictures/";

    private final AppUserRepository users;
    private final PictureStorage storage;

    public PictureService(AppUserRepository users, PictureStorage storage) {
        this.users = users;
        this.storage = storage;
    }

    // Adds or changes the picture. The old file is removed. Returns the new picture link.
    @Transactional
    public String upload(Long userId, MultipartFile file) {
        AppUser user = users.findById(userId).orElseThrow(NotFoundException::new);
        String newName = storage.save(userId, file);
        String oldUrl = user.getPictureUrl();
        user.setPictureUrl(URL_PREFIX + newName);
        users.save(user);
        removeFile(oldUrl);
        return user.getPictureUrl();
    }

    // Removes the picture. Does nothing if there was none.
    @Transactional
    public void remove(Long userId) {
        AppUser user = users.findById(userId).orElseThrow(NotFoundException::new);
        String oldUrl = user.getPictureUrl();
        if (oldUrl == null) {
            return;
        }
        user.setPictureUrl(null);
        users.save(user);
        removeFile(oldUrl);
    }

    private void removeFile(String url) {
        if (url != null && url.startsWith(URL_PREFIX)) {
            storage.delete(url.substring(URL_PREFIX.length()));
        }
    }
}