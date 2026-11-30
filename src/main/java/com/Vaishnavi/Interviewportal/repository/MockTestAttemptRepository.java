package com.Vaishnavi.Interviewportal.repository;
import com.Vaishnavi.Interviewportal.entity.MockTestAttempt;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MockTestAttemptRepository extends JpaRepository<MockTestAttempt, Long> {
    Optional<MockTestAttempt> findByIdAndSessionKey(Long id, String sessionKey);
}
