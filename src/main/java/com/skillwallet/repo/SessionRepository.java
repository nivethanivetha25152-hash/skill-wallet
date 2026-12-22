
package com.skillwallet.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillwallet.model.LearningSession;

public interface SessionRepository extends JpaRepository<LearningSession, Long> {

    List<LearningSession> findByExchangeRequestId(Long requestId);

}
