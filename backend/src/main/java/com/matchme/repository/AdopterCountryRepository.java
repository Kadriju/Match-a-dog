package com.matchme.repository;

import com.matchme.entity.AdopterCountry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdopterCountryRepository extends JpaRepository<AdopterCountry, Long> {

    List<AdopterCountry> findByAppUserIdOrderById(Long appUserId);

    void deleteByAppUserId(Long appUserId);
}
