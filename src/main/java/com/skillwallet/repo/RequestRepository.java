
package com.skillwallet.repo;

import com.skillwallet.model.ExchangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestRepository extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findByLearnerIdOrTeacherId(Long learnerId, Long teacherId);

}
