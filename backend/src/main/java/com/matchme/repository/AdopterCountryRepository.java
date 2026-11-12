package com.matchme.repository;

import com.matchme.entity.AdopterCountry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdopterCountryRepository extends JpaRepository<AdopterCountry, Long> {

    List<AdopterCountry> findByAppUserIdOrderById(Long appUserId);

    java.util.List<AdopterCountry> findByAppUserIdIn(java.util.Collection<Long> appUserIds);

    void deleteByAppUserId(Long appUserId);
}
