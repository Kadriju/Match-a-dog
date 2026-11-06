package com.matchme.repository;

import com.matchme.entity.ChatMessage;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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
}