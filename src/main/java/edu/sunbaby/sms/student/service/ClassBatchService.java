package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.academic.ClassBatchDto;
import edu.sunbaby.sms.student.dto.academic.CreateBatchRequest;
import edu.sunbaby.sms.student.entity.AcademicLevel;
import edu.sunbaby.sms.student.entity.BatchStatus;
import edu.sunbaby.sms.student.entity.ClassBatch;
import edu.sunbaby.sms.student.entity.User;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.AcademicLevelRepository;
import edu.sunbaby.sms.student.repository.ClassBatchRepository;
import edu.sunbaby.sms.student.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ClassBatchService {

    private final ClassBatchRepository batchRepository;
    private final AcademicLevelRepository levelRepository;
    private final UserRepository userRepository;

    public ClassBatchService(
            ClassBatchRepository batchRepository,
            AcademicLevelRepository levelRepository,
            UserRepository userRepository) {
        this.batchRepository = batchRepository;
        this.levelRepository = levelRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ClassBatchDto> search(Integer academicYear, String levelId, String teacherUserId, BatchStatus status) {
        return batchRepository.searchBatches(academicYear, levelId, teacherUserId, status)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public ClassBatchDto create(CreateBatchRequest req) {
        if (batchRepository.existsByBatchCodeIgnoreCase(req.batchCode().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "BATCH_CODE_EXISTS", "Batch code already exists.");
        }
        AcademicLevel level = levelRepository.findById(req.levelId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LEVEL_NOT_FOUND", "Academic level not found."));

        User teacher = null;
        if (StringUtils.hasText(req.teacherUserId())) {
            teacher = userRepository.findById(req.teacherUserId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TEACHER_NOT_FOUND", "Teacher user not found."));
        }

        ClassBatch batch = new ClassBatch();
        batch.setLevel(level);
        batch.setTeacher(teacher);
        batch.setBatchCode(req.batchCode().trim().toUpperCase());
        batch.setName(req.name().trim());
        batch.setScheduleSummary(req.scheduleSummary().trim());
        batch.setAcademicYear(req.academicYear());
        batch.setMaxCapacity(req.maxCapacity() != null ? req.maxCapacity() : 30);
        batch.setStatus(BatchStatus.ACTIVE);
        return toDto(batchRepository.save(batch));
    }

    @Transactional
    public ClassBatchDto update(String batchId, CreateBatchRequest req) {
        ClassBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BATCH_NOT_FOUND", "Class batch not found."));
        AcademicLevel level = levelRepository.findById(req.levelId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LEVEL_NOT_FOUND", "Academic level not found."));
        User teacher = null;
        if (StringUtils.hasText(req.teacherUserId())) {
            teacher = userRepository.findById(req.teacherUserId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TEACHER_NOT_FOUND", "Teacher user not found."));
        }
        batch.setLevel(level);
        batch.setTeacher(teacher);
        batch.setBatchCode(req.batchCode().trim().toUpperCase());
        batch.setName(req.name().trim());
        batch.setScheduleSummary(req.scheduleSummary().trim());
        batch.setAcademicYear(req.academicYear());
        if (req.maxCapacity() != null) {
            batch.setMaxCapacity(req.maxCapacity());
        }
        return toDto(batchRepository.save(batch));
    }

    private ClassBatchDto toDto(ClassBatch b) {
        return new ClassBatchDto(
                b.getId(),
                b.getBatchCode(),
                b.getName(),
                b.getScheduleSummary(),
                b.getAcademicYear(),
                b.getMaxCapacity(),
                b.getStatus(),
                b.getLevel().getId(),
                b.getLevel().getCode(),
                b.getLevel().getName(),
                b.getTeacher() != null ? b.getTeacher().getId() : null,
                b.getTeacher() != null ? b.getTeacher().getFullName() : null
        );
    }
}
