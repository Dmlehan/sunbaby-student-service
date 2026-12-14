package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.common.PageResponse;
import edu.sunbaby.sms.student.dto.internal.InternalBatchRosterDto;
import edu.sunbaby.sms.student.dto.internal.InternalStudentDto;
import edu.sunbaby.sms.student.dto.student.*;
import edu.sunbaby.sms.student.entity.*;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final AcademicLevelRepository levelRepository;
    private final ClassBatchRepository batchRepository;
    private final GuardianRepository guardianRepository;
    private final StudentGuardianRepository studentGuardianRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository studentRepository,
            AcademicLevelRepository levelRepository,
            ClassBatchRepository batchRepository,
            GuardianRepository guardianRepository,
            StudentGuardianRepository studentGuardianRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.levelRepository = levelRepository;
        this.batchRepository = batchRepository;
        this.guardianRepository = guardianRepository;
        this.studentGuardianRepository = studentGuardianRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<StudentDto> search(String query, String batchId, String levelId, StudentStatus status, Pageable pageable) {
        Page<StudentDto> page = studentRepository.searchStudents(
                StringUtils.hasText(query) ? query.trim() : null,
                StringUtils.hasText(batchId) ? batchId : null,
                StringUtils.hasText(levelId) ? levelId : null,
                status,
                pageable
        ).map(this::toDto);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public StudentDto getById(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student not found."));
        return toDto(student);
    }

    @Transactional(readOnly = true)
    public List<StudentDto> getBatchStudents(String batchId) {
        if (!batchRepository.existsById(batchId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Class batch not found.");
        }
        return studentRepository.findByCurrentBatchIdAndStatusOrderByLastNameAscFirstNameAsc(batchId, StudentStatus.ACTIVE)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public StudentDto register(CreateStudentRequest req) {
        AcademicLevel level = levelRepository.findById(req.currentLevelId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LEVEL_NOT_FOUND", "Academic level not found."));

        ClassBatch batch = null;
        if (StringUtils.hasText(req.currentBatchId())) {
            batch = batchRepository.findById(req.currentBatchId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Class batch not found."));
        }

        Student student = new Student();
        student.setStudentCode(generateNextStudentCode(req.enrollmentDate().getYear()));
        student.setFirstName(req.firstName().trim());
        student.setLastName(req.lastName().trim());
        student.setDateOfBirth(req.dateOfBirth());
        student.setGender(req.gender());
        student.setAddress(req.address());
        student.setCurrentLevel(level);
        student.setCurrentBatch(batch);
        student.setEnrollmentDate(req.enrollmentDate());
        student.setStatus(StudentStatus.ACTIVE);
        student = studentRepository.save(student);

        if (req.guardian() != null) {
            linkGuardianInternal(student, req.guardian());
        }

        return toDto(student);
    }

    @Transactional
    public StudentDto update(String studentId, UpdateStudentRequest req) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student not found."));
        AcademicLevel level = levelRepository.findById(req.currentLevelId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LEVEL_NOT_FOUND", "Academic level not found."));

        ClassBatch batch = null;
        if (StringUtils.hasText(req.currentBatchId())) {
            batch = batchRepository.findById(req.currentBatchId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Class batch not found."));
        }

        student.setFirstName(req.firstName().trim());
        student.setLastName(req.lastName().trim());
        student.setDateOfBirth(req.dateOfBirth());
        student.setGender(req.gender());
        student.setAddress(req.address());
        student.setCurrentLevel(level);
        student.setCurrentBatch(batch);
        return toDto(studentRepository.save(student));
    }

    @Transactional
    public StudentDto updateStatus(String studentId, StudentStatus status) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student not found."));
        student.setStatus(status);
        return toDto(studentRepository.save(student));
    }

    @Transactional
    public StudentDto addGuardian(String studentId, CreateGuardianRequest req) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student not found."));
        linkGuardianInternal(student, req);
        return toDto(student);
    }

    @Transactional(readOnly = true)
    public InternalStudentDto getInternalStudent(String studentId) {
        Student s = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "Student not found."));
        return toInternalDto(s);
    }

    @Transactional(readOnly = true)
    public InternalBatchRosterDto getInternalBatchRoster(String batchId) {
        ClassBatch b = batchRepository.findById(batchId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Batch not found."));
        List<InternalStudentDto> students = studentRepository
                .findByCurrentBatchIdAndStatusOrderByLastNameAscFirstNameAsc(batchId, StudentStatus.ACTIVE)
                .stream().map(this::toInternalDto).toList();
        return new InternalBatchRosterDto(b.getId(), b.getBatchCode(), b.getName(), b.getLevel().getId(), students);
    }

    @Transactional(readOnly = true)
    public List<InternalStudentDto> getActiveStudentsSummary() {
        return studentRepository.findByStatusOrderByStudentCodeAsc(StudentStatus.ACTIVE)
                .stream().map(this::toInternalDto).toList();
    }

    private void linkGuardianInternal(Student student, CreateGuardianRequest req) {
        Guardian guardian = new Guardian();
        guardian.setFullName(req.fullName().trim());
        guardian.setRelationship(req.relationship());
        guardian.setPhone(req.phone().trim());
        guardian.setEmail(StringUtils.hasText(req.email()) ? req.email().trim().toLowerCase() : null);
        guardian.setAddress(req.address());

        if (req.createParentUserAccount() && StringUtils.hasText(req.email())) {
            String email = req.email().trim().toLowerCase();
            User parentUser = userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
                Role parentRole = roleRepository.findByName(RoleName.ROLE_PARENT)
                        .orElseThrow(() -> new IllegalStateException("ROLE_PARENT missing"));
                String rawPassword = StringUtils.hasText(req.initialParentPassword())
                        ? req.initialParentPassword()
                        : UUID.randomUUID().toString();
                User u = new User();
                u.setEmail(email);
                u.setPasswordHash(passwordEncoder.encode(rawPassword));
                u.setFullName(req.fullName().trim());
                u.setPhone(req.phone().trim());
                u.setStatus(UserStatus.ACTIVE);
                u.setRoles(Set.of(parentRole));
                return userRepository.save(u);
            });
            guardian.setUser(parentUser);
        }

        guardian = guardianRepository.save(guardian);

        StudentGuardian link = new StudentGuardian();
        link.setId(new StudentGuardianId(student.getId(), guardian.getId()));
        link.setStudent(student);
        link.setGuardian(guardian);
        link.setPrimaryContact(req.primaryContact());
        studentGuardianRepository.save(link);
    }

    private String generateNextStudentCode(int year) {
        String prefix = "SBE-" + year + "-";
        long count = studentRepository.countByStudentCodePrefix(prefix, prefix.length()) + 1;
        String candidate = prefix + String.format("%04d", count);
        while (studentRepository.findByStudentCode(candidate).isPresent()) {
            count++;
            candidate = prefix + String.format("%04d", count);
        }
        return candidate;
    }

    private StudentDto toDto(Student s) {
        List<GuardianDto> guardians = studentGuardianRepository.findByStudentIdWithGuardian(s.getId())
                .stream()
                .map(sg -> {
                    Guardian g = sg.getGuardian();
                    return new GuardianDto(
                            g.getId(),
                            g.getUser() != null ? g.getUser().getId() : null,
                            g.getFullName(),
                            g.getRelationship(),
                            g.getPhone(),
                            g.getEmail(),
                            g.getAddress(),
                            sg.isPrimaryContact()
                    );
                }).toList();

        return new StudentDto(
                s.getId(),
                s.getStudentCode(),
                s.getUser() != null ? s.getUser().getId() : null,
                s.getFirstName(),
                s.getLastName(),
                s.getDateOfBirth(),
                s.getGender(),
                s.getAddress(),
                s.getProfilePhotoGcsPath(),
                s.getCurrentLevel().getId(),
                s.getCurrentLevel().getCode(),
                s.getCurrentLevel().getName(),
                s.getCurrentBatch() != null ? s.getCurrentBatch().getId() : null,
                s.getCurrentBatch() != null ? s.getCurrentBatch().getBatchCode() : null,
                s.getCurrentBatch() != null ? s.getCurrentBatch().getName() : null,
                s.getEnrollmentDate(),
                s.getStatus(),
                guardians
        );
    }

    private InternalStudentDto toInternalDto(Student s) {
        return new InternalStudentDto(
                s.getId(),
                s.getStudentCode(),
                s.getFirstName() + " " + s.getLastName(),
                s.getCurrentLevel().getId(),
                s.getCurrentLevel().getCode(),
                s.getCurrentBatch() != null ? s.getCurrentBatch().getId() : null,
                s.getCurrentBatch() != null ? s.getCurrentBatch().getName() : null,
                s.getStatus()
        );
    }
}
