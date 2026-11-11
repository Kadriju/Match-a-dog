package com.matchme.repository;

import com.matchme.entity.DogProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DogProfileRepository extends JpaRepository<DogProfile, Long> {

    Optional<DogProfile> findByAppUserId(Long appUserId);

    java.util.List<DogProfile> findByAppUserIdIn(java.util.Collection<Long> appUserIds);
}