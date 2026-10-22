package com.matchme.repository;

import com.matchme.entity.AdopterProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdopterProfileRepository extends JpaRepository<AdopterProfile, Long> {

    Optional<AdopterProfile> findByAppUserId(Long appUserId);
}