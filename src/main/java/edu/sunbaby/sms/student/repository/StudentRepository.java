package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.Student;
import edu.sunbaby.sms.student.entity.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, String> {
    Optional<Student> findByUserId(String userId);
    Optional<Student> findByStudentCode(String studentCode);
    @Query("SELECT COUNT(s) FROM Student s WHERE SUBSTRING(s.studentCode, 1, :prefixLen) = :prefix")
    long countByStudentCodePrefix(@Param("prefix") String prefix, @Param("prefixLen") int prefixLen);

    List<Student> findByCurrentBatchIdAndStatusOrderByLastNameAscFirstNameAsc(String batchId, StudentStatus status);
    List<Student> findByStatusOrderByStudentCodeAsc(StudentStatus status);

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.currentLevel
            LEFT JOIN FETCH s.currentBatch
            WHERE (:query IS NULL OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:batchId IS NULL OR s.currentBatch.id = :batchId)
              AND (:levelId IS NULL OR s.currentLevel.id = :levelId)
              AND (:status IS NULL OR s.status = :status)
            """)
    Page<Student> searchStudents(
            @Param("query") String query,
            @Param("batchId") String batchId,
            @Param("levelId") String levelId,
            @Param("status") StudentStatus status,
            Pageable pageable
    );
}
