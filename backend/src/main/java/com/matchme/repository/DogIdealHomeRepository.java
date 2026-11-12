package com.matchme.repository;

import com.matchme.entity.DogIdealHome;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DogIdealHomeRepository extends JpaRepository<DogIdealHome, Long> {

    Optional<DogIdealHome> findByAppUserId(Long appUserId);

    java.util.List<DogIdealHome> findByAppUserIdIn(java.util.Collection<Long> appUserIds);
}