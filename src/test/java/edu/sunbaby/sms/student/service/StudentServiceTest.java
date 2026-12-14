package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.student.CreateGuardianRequest;
import edu.sunbaby.sms.student.dto.student.CreateStudentRequest;
import edu.sunbaby.sms.student.dto.student.StudentDto;
import edu.sunbaby.sms.student.entity.*;
import edu.sunbaby.sms.student.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock private StudentRepository studentRepository;
    @Mock private AcademicLevelRepository levelRepository;
    @Mock private ClassBatchRepository batchRepository;
    @Mock private GuardianRepository guardianRepository;
    @Mock private StudentGuardianRepository studentGuardianRepository;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentService studentService;

    @Test
    void registerShouldGenerateStudentCodeAndLinkGuardian() {
        AcademicLevel level = new AcademicLevel();
        level.setId("lvl-1");
        level.setCode("MOVERS");
        level.setName("Movers");
        level.setDefaultMonthlyFee(new BigDecimal("4500.00"));

        when(levelRepository.findById("lvl-1")).thenReturn(Optional.of(level));
        when(studentRepository.countByStudentCodePrefix("SBE-2026-", 9)).thenReturn(0L);
        when(studentRepository.findByStudentCode("SBE-2026-0001")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId("st-1");
            return s;
        });
        when(guardianRepository.save(any(Guardian.class))).thenAnswer(inv -> {
            Guardian g = inv.getArgument(0);
            g.setId("g-1");
            return g;
        });
        when(studentGuardianRepository.save(any(StudentGuardian.class))).thenAnswer(inv -> inv.getArgument(0));
        when(studentGuardianRepository.findByStudentIdWithGuardian("st-1")).thenReturn(List.of());

        CreateStudentRequest req = new CreateStudentRequest(
                "Aarav", "Perera", LocalDate.of(2016, 5, 14), Gender.MALE,
                "Colombo", "lvl-1", null, LocalDate.of(2026, 12, 1),
                new CreateGuardianRequest("Nimali Perera", GuardianRelationship.MOTHER, "+94771234567",
                        "parent@sunbaby.edu", "Colombo", true, false, null)
        );

        StudentDto result = studentService.register(req);

        assertThat(result.studentCode()).isEqualTo("SBE-2026-0001");
        assertThat(result.firstName()).isEqualTo("Aarav");
        assertThat(result.status()).isEqualTo(StudentStatus.ACTIVE);
    }
}
