package com.matchme.repository;

import com.matchme.entity.ChatMessage;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // The newest messages between two users, newest first.
    @Query("""
            select m from ChatMessage m
            where (m.senderId = :userA and m.receiverId = :userB)
               or (m.senderId = :userB and m.receiverId = :userA)
            order by m.id desc
            """)
    List<ChatMessage> findNewestBetween(Long userA, Long userB, Pageable pageable);

    // Messages older than the message with id `before`, newest first.
    @Query("""
            select m from ChatMessage m
            where ((m.senderId = :userA and m.receiverId = :userB)
                or (m.senderId = :userB and m.receiverId = :userA))
              and m.id < :before
            order by m.id desc
            """)
    List<ChatMessage> findOlderBetween(Long userA, Long userB, Long before, Pageable pageable);

    // The last message of every chat the user takes part in, most recent first.
    @Query("""
            select m from ChatMessage m
            where m.id in (
                select max(m2.id) from ChatMessage m2
                where m2.senderId = :userId or m2.receiverId = :userId
                group by case when m2.senderId = :userId then m2.receiverId else m2.senderId end
            )
            order by m.id desc
            """)
    List<ChatMessage> findLastMessagePerChat(Long userId);

    // How many messages from `senderId` to `receiverId` are not read yet.
    @Query("""
            select count(m) from ChatMessage m
            where m.senderId = :senderId and m.receiverId = :receiverId and m.readAt is null
            """)
    long countUnread(Long senderId, Long receiverId);

    // Marks every unread message from `senderId` to `receiverId` as read. Returns how many.
    @Modifying
    @Query("""
            update ChatMessage m set m.readAt = :readAt
            where m.senderId = :senderId and m.receiverId = :receiverId and m.readAt is null
            """)
    int markRead(Long senderId, Long receiverId, OffsetDateTime readAt);
}