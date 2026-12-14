package edu.sunbaby.sms.student.service;

import edu.sunbaby.sms.student.dto.academic.AcademicLevelDto;
import edu.sunbaby.sms.student.dto.academic.CreateAcademicLevelRequest;
import edu.sunbaby.sms.student.entity.AcademicLevel;
import edu.sunbaby.sms.student.exception.ApiException;
import edu.sunbaby.sms.student.repository.AcademicLevelRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AcademicLevelService {

    private final AcademicLevelRepository repository;

    public AcademicLevelService(AcademicLevelRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<AcademicLevelDto> listActive() {
        return repository.findByActiveTrueOrderByCodeAsc().stream().map(this::toDto).toList();
    }

    @Transactional
    public AcademicLevelDto create(CreateAcademicLevelRequest req) {
        if (repository.existsByCodeIgnoreCase(req.code().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "LEVEL_CODE_EXISTS", "Academic level code already exists.");
        }
        AcademicLevel level = new AcademicLevel();
        level.setCode(req.code().trim().toUpperCase());
        level.setName(req.name().trim());
        level.setDefaultMonthlyFee(req.defaultMonthlyFee());
        level.setCurrency(req.currency() != null && !req.currency().isBlank() ? req.currency().trim().toUpperCase() : "LKR");
        level.setDescription(req.description());
        level.setActive(true);
        return toDto(repository.save(level));
    }

    @Transactional
    public AcademicLevelDto update(String levelId, CreateAcademicLevelRequest req) {
        AcademicLevel level = repository.findById(levelId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LEVEL_NOT_FOUND", "Academic level not found."));
        level.setCode(req.code().trim().toUpperCase());
        level.setName(req.name().trim());
        level.setDefaultMonthlyFee(req.defaultMonthlyFee());
        if (req.currency() != null && !req.currency().isBlank()) {
            level.setCurrency(req.currency().trim().toUpperCase());
        }
        level.setDescription(req.description());
        return toDto(repository.save(level));
    }

    private AcademicLevelDto toDto(AcademicLevel l) {
        return new AcademicLevelDto(
                l.getId(), l.getCode(), l.getName(), l.getDefaultMonthlyFee(), l.getCurrency(), l.getDescription(), l.isActive());
    }
}
