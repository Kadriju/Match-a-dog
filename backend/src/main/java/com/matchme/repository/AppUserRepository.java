package com.matchme.repository;

import com.matchme.entity.AppUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    boolean existsByEmail(String email);

    Optional<AppUser> findByEmail(String email);

    List<AppUser> findByRole(String role);

    Optional<AppUser> findByPictureUrl(String pictureUrl);
}