package com.matchme.repository;

import com.matchme.entity.Dismissal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DismissalRepository extends JpaRepository<Dismissal, Long> {

    boolean existsByAppUserIdAndDismissedUserId(Long appUserId, Long dismissedUserId);

    @Query("select d.dismissedUserId from Dismissal d where d.appUserId = :appUserId")
    List<Long> findDismissedUserIds(Long appUserId);
}