package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.Role;
import edu.sunbaby.sms.student.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(RoleName name);
}
