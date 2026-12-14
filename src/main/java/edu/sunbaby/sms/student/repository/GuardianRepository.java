package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.Guardian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GuardianRepository extends JpaRepository<Guardian, String> {
    Optional<Guardian> findByUserId(String userId);
    Optional<Guardian> findByEmailIgnoreCase(String email);
}
