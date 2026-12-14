package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.RoleName;
import edu.sunbaby.sms.student.entity.User;
import edu.sunbaby.sms.student.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN u.roles r
            WHERE (:role IS NULL OR r.name = :role)
              AND (:status IS NULL OR u.status = :status)
            """)
    Page<User> searchUsers(@Param("role") RoleName role, @Param("status") UserStatus status, Pageable pageable);
}
