package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, String> {
    Optional<AttendanceSession> findByBatchIdAndSessionDate(String batchId, LocalDate sessionDate);
    List<AttendanceSession> findByBatchIdAndSessionDateBetweenOrderBySessionDateDesc(
            String batchId, LocalDate from, LocalDate to);
}
