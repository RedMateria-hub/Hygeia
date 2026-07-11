package org.example.conversations.repositories;

import org.example.conversations.entities.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findByUser1UserIdOrUser2UserId(Long user1Id, Long user2Id);

    @Query("""
           SELECT c
           FROM Conversation c
           WHERE (c.user1.userId = :user1Id AND c.user2.userId = :user2Id)
              OR (c.user1.userId = :user2Id AND c.user2.userId = :user1Id)
           """)
    Optional<Conversation> findByUsers(@Param("user1Id") Long user1Id,
                                       @Param("user2Id") Long user2Id);
}

