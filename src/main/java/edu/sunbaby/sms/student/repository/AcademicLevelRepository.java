package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.AcademicLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AcademicLevelRepository extends JpaRepository<AcademicLevel, String> {
    Optional<AcademicLevel> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    List<AcademicLevel> findByActiveTrueOrderByCodeAsc();
}
