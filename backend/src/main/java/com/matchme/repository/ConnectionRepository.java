package com.matchme.repository;

import com.matchme.entity.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    // True when the two users have an accepted connection, whoever sent the request.
    @Query("""
            select case when count(c) > 0 then true else false end
            from Connection c
            where c.status = 'accepted'
              and ((c.requesterId = :userA and c.receiverId = :userB)
                or (c.requesterId = :userB and c.receiverId = :userA))
            """)
    boolean areConnected(Long userA, Long userB);
}