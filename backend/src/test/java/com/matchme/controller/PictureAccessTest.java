package com.matchme.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.matchme.dto.RegisterRequest;
import com.matchme.entity.AppUser;
import com.matchme.exception.NotFoundException;
import com.matchme.repository.AppUserRepository;
import com.matchme.service.AuthService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;


@SpringBootTest
@Transactional
class PictureAccessTest {

    @Autowired
    private PictureController controller;
    @Autowired
    private AuthService authService;
    @Autowired
    private AppUserRepository users;

    private Long register(String role) {
        String email = role + "-" + UUID.randomUUID() + "@test.example";
        return authService.register(new RegisterRequest(email, "secret123", "Test " + role, role));
    }

    private Jwt jwtFor(Long userId) {
        return Jwt.withTokenValue("t")
                .header("alg", "none")
                .subject(String.valueOf(userId))
                .build();
    }

    @Test
    void anUnknownFileGives404() {
        Long caller = register("adopter");

        assertThrows(NotFoundException.class,
                () -> controller.picture(jwtFor(caller), "does-not-exist.png"));
    }

    @Test
    void aFileOfAUserTheCallerMayNotSeeGives404() {
        Long owner = register("dog");
        Long stranger = register("adopter");
        AppUser ownerUser = users.findById(owner).orElseThrow();
        ownerUser.setPictureUrl("/pictures/owner-picture.png");
        users.saveAndFlush(ownerUser);

        // the stranger is not recommended, requested or connected to the owner
        assertThrows(NotFoundException.class,
                () -> controller.picture(jwtFor(stranger), "owner-picture.png"));
    }
}