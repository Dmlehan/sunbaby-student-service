package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.attendance.StudentAttendanceSummaryDto;
import edu.sunbaby.sms.student.entity.*;
import edu.sunbaby.sms.student.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock private AttendanceSessionRepository sessionRepository;
    @Mock private AttendanceRecordRepository recordRepository;
    @Mock private ClassBatchRepository batchRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AttendanceService attendanceService;

    @Test
    void shouldCalculateAttendancePercentageCorrectly() {
        Student student = new Student();
        student.setId("st-1");
        student.setStudentCode("SBE-2026-0001");
        student.setFirstName("Aarav");
        student.setLastName("Perera");

        AttendanceSession s1 = new AttendanceSession();
        s1.setId("sess-1");
        s1.setSessionDate(LocalDate.of(2026, 12, 1));

        AttendanceRecord r1 = record(s1, student, AttendanceStatus.PRESENT);
        AttendanceRecord r2 = record(s1, student, AttendanceStatus.LATE);
        AttendanceRecord r3 = record(s1, student, AttendanceStatus.ABSENT);
        AttendanceRecord r4 = record(s1, student, AttendanceStatus.EXCUSED);

        when(studentRepository.findById("st-1")).thenReturn(Optional.of(student));
        when(recordRepository.findByStudentIdAndDateRange("st-1", null, null)).thenReturn(List.of(r1, r2, r3, r4));

        StudentAttendanceSummaryDto summary = attendanceService.getStudentSummary("st-1", null, null);

        assertThat(summary.totalSessions()).isEqualTo(4);
        assertThat(summary.presentCount()).isEqualTo(1);
        assertThat(summary.lateCount()).isEqualTo(1);
        assertThat(summary.absentCount()).isEqualTo(1);
        assertThat(summary.excusedCount()).isEqualTo(1);
        assertThat(summary.attendancePercentage()).isEqualTo(50.0);
    }

    private AttendanceRecord record(AttendanceSession s, Student st, AttendanceStatus status) {
        AttendanceRecord r = new AttendanceRecord();
        r.setSession(s);
        r.setStudent(st);
        r.setStatus(status);
        return r;
    }
}
