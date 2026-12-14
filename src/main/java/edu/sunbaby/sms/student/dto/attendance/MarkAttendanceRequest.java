package edu.sunbaby.sms.student.dto.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record MarkAttendanceRequest(
        @NotBlank String batchId,
        @NotNull LocalDate sessionDate,
        @Size(max = 200) String topic,
        @NotEmpty @Valid List<AttendanceRecordRequest> records
) {}
