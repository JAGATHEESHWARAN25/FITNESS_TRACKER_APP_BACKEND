package com.examly.springapp.repository;

import com.examly.springapp.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByCreatedAtAsc(
        Long senderId, Long receiverId, Long receiverId2, Long senderId2
    );
}
