package com.matchme.repository;

import java.util.List;
import com.matchme.entity.Connection;
import java.util.Optional;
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

        // The ids of everyone the user is connected to.
    @Query("""
            select case when c.requesterId = :userId then c.receiverId else c.requesterId end
            from Connection c
            where c.status = 'accepted'
              and (c.requesterId = :userId or c.receiverId = :userId)
            """)
    List<Long> findConnectedUserIds(Long userId);
    // The connection or request between two users, in either direction (any status).
    @Query("""
            select c from Connection c
            where (c.requesterId = :userA and c.receiverId = :userB)
               or (c.requesterId = :userB and c.receiverId = :userA)
            """)
    Optional<Connection> findBetween(Long userA, Long userB);

    // The pending request that `requesterId` sent to `receiverId`.
    Optional<Connection> findByRequesterIdAndReceiverIdAndStatus(Long requesterId, Long receiverId, String status);

    // Incoming pending requests, newest first.
    List<Connection> findByReceiverIdAndStatusOrderByDateCreatedDesc(Long receiverId, String status);

    // Accepted connections of a user (either side), most recently connected first.
    @Query("""
            select c from Connection c
            where c.status = 'accepted'
              and (c.requesterId = :userId or c.receiverId = :userId)
            order by c.dateUpdated desc
            """)
    List<Connection> findAcceptedOf(Long userId);

    // Ids of everyone who is connected to the user or has a request with the user, either direction.
    @Query("""
            select case when c.requesterId = :userId then c.receiverId else c.requesterId end
            from Connection c
            where c.requesterId = :userId or c.receiverId = :userId
            """)
    List<Long> findRelatedUserIds(Long userId);
}