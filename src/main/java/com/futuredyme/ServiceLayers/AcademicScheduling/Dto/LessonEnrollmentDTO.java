package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record LessonEnrollmentDTO(Long id, String lessonCycleId, Long periodId, Long userRoleId) {
    public static LessonEnrollmentDTO extract(WorkTaskSeriesUnitEnrollment workTaskSeriesUnitEnrollment) {
        return new LessonEnrollmentDTO(
                workTaskSeriesUnitEnrollment.getId(),
                workTaskSeriesUnitEnrollment.getServiceProductCycleEnrollment().getServiceProductCycle().getId().toString(),
                workTaskSeriesUnitEnrollment.getCycleSubspan().getId(),
                workTaskSeriesUnitEnrollment.getUserPartyRole().getId()
        );
    }
}
