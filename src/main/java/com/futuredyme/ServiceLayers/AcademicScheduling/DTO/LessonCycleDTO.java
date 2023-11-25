package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import jakarta.persistence.criteria.CriteriaBuilder;

import java.util.List;
import java.util.Map;

public record LessonCycleDTO(
        Map<Long, String> periodVenueAssignments,
        List<Integer> enrolledStudentIds,
        List<Integer> assignedTeacherIds,
        Integer requiredNumberOfPeriods,
        String name,
        String subject,
        String id) {
}
