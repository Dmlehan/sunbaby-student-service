package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StudentRepositoryTest {

    @Autowired private RoleRepository roleRepository;
    @Autowired private AcademicLevelRepository levelRepository;
    @Autowired private StudentRepository studentRepository;

    @Test
    void flywayShouldSeedAllFourRoles() {
        assertThat(roleRepository.findByName(RoleName.ROLE_ADMIN)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_TEACHER)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_STUDENT)).isPresent();
        assertThat(roleRepository.findByName(RoleName.ROLE_PARENT)).isPresent();
    }

    @Test
    void shouldPersistSearchAndEnforceUniqueStudentCode() {
        AcademicLevel level = new AcademicLevel();
        level.setCode("STARTER_REPO");
        level.setName("Phonics Starter");
        level.setDefaultMonthlyFee(new BigDecimal("3500.00"));
        level = levelRepository.saveAndFlush(level);

        Student s1 = new Student();
        s1.setStudentCode("SBE-2026-9001");
        s1.setFirstName("Kavya");
        s1.setLastName("Silva");
        s1.setDateOfBirth(LocalDate.of(2017, 3, 10));
        s1.setGender(Gender.FEMALE);
        s1.setCurrentLevel(level);
        s1.setEnrollmentDate(LocalDate.of(2026, 12, 1));
        studentRepository.saveAndFlush(s1);

        Page<Student> found = studentRepository.searchStudents("Kavya", null, level.getId(), StudentStatus.ACTIVE, PageRequest.of(0, 10));
        assertThat(found.getTotalElements()).isEqualTo(1);

        Student duplicate = new Student();
        duplicate.setStudentCode("SBE-2026-9001");
        duplicate.setFirstName("Other");
        duplicate.setLastName("Child");
        duplicate.setDateOfBirth(LocalDate.of(2017, 4, 1));
        duplicate.setGender(Gender.MALE);
        duplicate.setCurrentLevel(level);
        duplicate.setEnrollmentDate(LocalDate.of(2026, 12, 1));

        assertThatThrownBy(() -> studentRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
