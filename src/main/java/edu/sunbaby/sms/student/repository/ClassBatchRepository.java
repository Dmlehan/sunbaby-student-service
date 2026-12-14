package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.BatchStatus;
import edu.sunbaby.sms.student.entity.ClassBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClassBatchRepository extends JpaRepository<ClassBatch, String> {
    boolean existsByBatchCodeIgnoreCase(String batchCode);

    @Query("""
            SELECT b FROM ClassBatch b
            JOIN FETCH b.level
            LEFT JOIN FETCH b.teacher
            WHERE (:academicYear IS NULL OR b.academicYear = :academicYear)
              AND (:levelId IS NULL OR b.level.id = :levelId)
              AND (:teacherUserId IS NULL OR b.teacher.id = :teacherUserId)
              AND (:status IS NULL OR b.status = :status)
            ORDER BY b.academicYear DESC, b.batchCode ASC
            """)
    List<ClassBatch> searchBatches(
            @Param("academicYear") Integer academicYear,
            @Param("levelId") String levelId,
            @Param("teacherUserId") String teacherUserId,
            @Param("status") BatchStatus status
    );
}
