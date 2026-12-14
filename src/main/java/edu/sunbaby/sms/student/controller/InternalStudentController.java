package edu.sunbaby.sms.student.controller;

import edu.sunbaby.sms.student.dto.internal.InternalBatchRosterDto;
import edu.sunbaby.sms.student.dto.internal.InternalStudentDto;
import edu.sunbaby.sms.student.service.StudentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal/v1")
public class InternalStudentController {

    private final StudentService studentService;

    public InternalStudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students/{studentId}")
    public InternalStudentDto getStudent(@PathVariable String studentId) {
        return studentService.getInternalStudent(studentId);
    }

    @GetMapping("/batches/{batchId}/roster")
    public InternalBatchRosterDto getBatchRoster(@PathVariable String batchId) {
        return studentService.getInternalBatchRoster(batchId);
    }

    @GetMapping("/students/active-summary")
    public List<InternalStudentDto> getActiveStudentsSummary() {
        return studentService.getActiveStudentsSummary();
    }
}
