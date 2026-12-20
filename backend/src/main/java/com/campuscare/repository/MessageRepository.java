package com.campuscare.repository;
import com.campuscare.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByRecipientIdOrSenderIdOrderByCreatedAtDesc(Long recipientId, Long senderId);
    long countByRecipientIdAndIsReadFalse(Long recipientId);
}
