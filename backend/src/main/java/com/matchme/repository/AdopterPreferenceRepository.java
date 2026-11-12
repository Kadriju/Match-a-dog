package com.matchme.repository;

import com.matchme.entity.AdopterPreference;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdopterPreferenceRepository extends JpaRepository<AdopterPreference, Long> {

    Optional<AdopterPreference> findByAppUserId(Long appUserId);

    java.util.List<AdopterPreference> findByAppUserIdIn(java.util.Collection<Long> appUserIds);
}