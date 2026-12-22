package com.skillwallet.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillwallet.model.ChatMessage;

public interface MessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByExchangeRequestIdOrderBySentAtAsc(Long requestId);

}