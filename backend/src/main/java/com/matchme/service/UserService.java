package com.matchme.service;

import com.matchme.dto.MeResponse;
import com.matchme.dto.UpdateMeRequest;
import com.matchme.dto.UserResponse;
import com.matchme.entity.AppUser;
import com.matchme.exception.NotFoundException;
import com.matchme.repository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final AppUserRepository users;

    public UserService(AppUserRepository users) {
        this.users = users;
    }

    public UserResponse getUser(Long id) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        return new UserResponse(user.getId(), user.getName(), user.getPictureUrl());
    }

    public MeResponse getMe(Long id) {
        return toMe(users.findById(id).orElseThrow(NotFoundException::new));
    }

    public MeResponse updateMe(Long id, UpdateMeRequest request) {
        AppUser user = users.findById(id).orElseThrow(NotFoundException::new);
        user.setName(request.name().trim());
        return toMe(users.save(user));
    }

    private MeResponse toMe(AppUser user) {
        // profileComplete is calculated properly in step 5
        return new MeResponse(user.getId(), user.getName(), user.getPictureUrl(),
                user.getEmail(), user.getRole(), false);
    }
}