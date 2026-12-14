package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.attendance.*;
import edu.sunbaby.sms.student.entity.*;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final ClassBatchRepository batchRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public AttendanceService(
            AttendanceSessionRepository sessionRepository,
            AttendanceRecordRepository recordRepository,
            ClassBatchRepository batchRepository,
            StudentRepository studentRepository,
            UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.batchRepository = batchRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AttendanceSessionDto markSession(MarkAttendanceRequest req, String markerUserId) {
        ClassBatch batch = batchRepository.findById(req.batchId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Class batch not found."));

        if (sessionRepository.findByBatchIdAndSessionDate(req.batchId(), req.sessionDate()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "ATTENDANCE_SESSION_EXISTS",
                    "Attendance session already recorded for this batch and date.");
        }

        User marker = userRepository.findById(markerUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Marker user not found."));

        AttendanceSession session = new AttendanceSession();
        session.setBatch(batch);
        session.setSessionDate(req.sessionDate());
        session.setTopic(req.topic());
        session.setMarkedBy(marker);
        session = sessionRepository.save(session);

        List<AttendanceRecord> savedRecords = new ArrayList<>();
        for (AttendanceRecordRequest item : req.records()) {
            Student student = studentRepository.findById(item.studentId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND",
                            "Student not found: " + item.studentId()));
            AttendanceRecord record = new AttendanceRecord();
            record.setSession(session);
            record.setStudent(student);
            record.setStatus(item.status());
            record.setRemarks(item.remarks());
            savedRecords.add(recordRepository.save(record));
        }

        return toSessionDto(session, savedRecords);
    }

    @Transactional
    public AttendanceSessionDto updateSession(String sessionId, MarkAttendanceRequest req) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Attendance session not found."));
        session.setTopic(req.topic());
        sessionRepository.save(session);

        Map<String, AttendanceRecord> existingByStudent = recordRepository.findBySessionIdWithStudent(sessionId)
                .stream().collect(Collectors.toMap(r -> r.getStudent().getId(), r -> r));

        List<AttendanceRecord> updated = new ArrayList<>();
        for (AttendanceRecordRequest item : req.records()) {
            AttendanceRecord record = existingByStudent.get(item.studentId());
            if (record == null) {
                Student student = studentRepository.findById(item.studentId())
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND",
                                "Student not found: " + item.studentId()));
                record = new AttendanceRecord();
                record.setSession(session);
                record.setStudent(student);
            }
            record.setStatus(item.status());
            record.setRemarks(item.remarks());
            updated.add(recordRepository.save(record));
        }

        return toSessionDto(session, updated);
    }

    @Transactional(readOnly = true)
    public List<AttendanceSessionDto> getBatchAttendance(String batchId, LocalDate from, LocalDate to) {
        if (!batchRepository.existsById(batchId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Class batch not found.");
        }
        LocalDate effectiveFrom = from != null ? from : LocalDate.now().minusMonths(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now().plusDays(1);
        return sessionRepository.findByBatchIdAndSessionDateBetweenOrderBySessionDateDesc(batchId, effectiveFrom, effectiveTo)
                .stream()
                .map(s -> toSessionDto(s, recordRepository.findBySessionIdWithStudent(s.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentAttendanceSummaryDto getStudentSummary(String studentId, LocalDate from, LocalDate to) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student not found."));

        List<AttendanceRecord> records = recordRepository.findByStudentIdAndDateRange(studentId, from, to);
        long present = records.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
        long late = records.stream().filter(r -> r.getStatus() == AttendanceStatus.LATE).count();
        long absent = records.stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count();
        long excused = records.stream().filter(r -> r.getStatus() == AttendanceStatus.EXCUSED).count();
        long total = records.size();

        double pct = total == 0 ? 0.0 : Math.round(((present + late) * 10000.0) / total) / 100.0;

        List<StudentAttendanceSummaryDto.SessionEntry> history = records.stream()
                .map(r -> new StudentAttendanceSummaryDto.SessionEntry(
                        r.getSession().getId(),
                        r.getSession().getSessionDate(),
                        r.getSession().getTopic(),
                        r.getStatus(),
                        r.getRemarks()
                )).toList();

        return new StudentAttendanceSummaryDto(
                student.getId(),
                student.getStudentCode(),
                student.getFirstName() + " " + student.getLastName(),
                total,
                present,
                late,
                absent,
                excused,
                pct,
                history
        );
    }

    private AttendanceSessionDto toSessionDto(AttendanceSession s, List<AttendanceRecord> records) {
        List<AttendanceRecordDto> recordDtos = records.stream()
                .map(r -> new AttendanceRecordDto(
                        r.getId(),
                        r.getStudent().getId(),
                        r.getStudent().getStudentCode(),
                        r.getStudent().getFirstName() + " " + r.getStudent().getLastName(),
                        r.getStatus(),
                        r.getRemarks(),
                        r.getMarkedAt()
                )).toList();

        return new AttendanceSessionDto(
                s.getId(),
                s.getBatch().getId(),
                s.getBatch().getBatchCode(),
                s.getSessionDate(),
                s.getTopic(),
                s.getMarkedBy().getId(),
                s.getCreatedAt(),
                recordDtos
        );
    }
}
