package com.kmp.cargonaut.Message;

import com.kmp.cargonaut.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    @Query("SELECT m FROM Message m WHERE (m.sender = :user1 AND m.recipient = :user2) OR (m.sender = :user2 AND m.recipient = :user1) ORDER BY m.timestamp ASC")
    List<Message> findConversationBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);

    @Modifying
    @Query("UPDATE Message m SET m.read = true WHERE m.recipient = :recipient AND m.read = false")
    void markMessagesAsRead(@Param("recipient") User recipient);

    @Query(value = """
    SELECT m.*
    FROM message m
    INNER JOIN (
        SELECT\s
            CASE\s
                WHEN m.sender_id = :userId THEN m.recipient_id\s
                ELSE m.sender_id\s
            END AS chatPartnerId,
            MAX(m.timestamp) AS latestTimestamp
        FROM message m
        WHERE m.sender_id = :userId OR m.recipient_id = :userId
        GROUP BY chatPartnerId
    ) latestMessages
    ON ((m.sender_id = :userId AND m.recipient_id = latestMessages.chatPartnerId) OR\s
        (m.recipient_id = :userId AND m.sender_id = latestMessages.chatPartnerId))
    AND m.timestamp = latestMessages.latestTimestamp
   \s""", nativeQuery = true)
    List<Message> findLatestMessagesForEachChatPartner(@Param("userId") Long userId);
}