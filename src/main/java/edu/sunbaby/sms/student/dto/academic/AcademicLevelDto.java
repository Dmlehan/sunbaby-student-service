package edu.sunbaby.sms.student.dto.academic;

import java.math.BigDecimal;

public record AcademicLevelDto(
        String id,
        String code,
        String name,
        BigDecimal defaultMonthlyFee,
        String currency,
        String description,
        boolean active
) {}
