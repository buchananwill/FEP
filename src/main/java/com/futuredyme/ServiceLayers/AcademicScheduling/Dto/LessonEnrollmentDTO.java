package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.ServiceScheduling.WorkTaskSeriesUnitEnrollment;

public record LessonEnrollmentDTO(Long id, String lessonCycleId, Integer periodId, Integer userRoleId) {
    public static LessonEnrollmentDTO extract(WorkTaskSeriesUnitEnrollment workTaskSeriesUnitEnrollment) {
        return new LessonEnrollmentDTO(
                workTaskSeriesUnitEnrollment.getId(),
                workTaskSeriesUnitEnrollment.getServiceProductCycleEnrollment().getServiceProductCycle().getId().toString(),
                workTaskSeriesUnitEnrollment.getCycleSubspan().getId(),
                workTaskSeriesUnitEnrollment.getUserPartyRole().getId()
        );
    }
}
