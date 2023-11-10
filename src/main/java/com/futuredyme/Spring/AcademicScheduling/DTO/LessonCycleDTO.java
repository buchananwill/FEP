package com.futuredyme.Spring.AcademicScheduling.DTO;

import java.util.List;
import java.util.Map;

public record LessonCycleDTO(
        Map<Long, String> periodVenueAssignments,
        List<Long> enrolledStudentIds,
        List<Long> assignedTeacherIds,
        Integer requiredNumberOfPeriods,
        String name,
        String subject,
        Integer id) {
}
