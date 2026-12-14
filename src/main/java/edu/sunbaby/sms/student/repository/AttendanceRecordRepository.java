package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, String> {
    @Query("SELECT ar FROM AttendanceRecord ar JOIN FETCH ar.student WHERE ar.session.id = :sessionId ORDER BY ar.student.lastName, ar.student.firstName")
    List<AttendanceRecord> findBySessionIdWithStudent(@Param("sessionId") String sessionId);

    @Query("""
            SELECT ar FROM AttendanceRecord ar
            JOIN FETCH ar.session s
            WHERE ar.student.id = :studentId
              AND (:from IS NULL OR s.sessionDate >= :from)
              AND (:to IS NULL OR s.sessionDate <= :to)
            ORDER BY s.sessionDate DESC
            """)
    List<AttendanceRecord> findByStudentIdAndDateRange(
            @Param("studentId") String studentId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
