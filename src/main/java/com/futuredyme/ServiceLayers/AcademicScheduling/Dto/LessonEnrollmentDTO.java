package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Generic.Data.ServiceScheduling.ServiceProductEnrollment;

public record LessonEnrollmentDTO(Long id, String lessonCycleId, Integer periodId, Integer userRoleId) {
    public static LessonEnrollmentDTO extract(ServiceProductEnrollment serviceProductEnrollment) {
        return new LessonEnrollmentDTO(
                serviceProductEnrollment.getId(),
                serviceProductEnrollment.getServiceProductCycleEnrollment().getServiceProductCycle().getId().toString(),
                serviceProductEnrollment.getCycleSubspan().getId(),
                serviceProductEnrollment.getUserPartyRole().getId()
        );
    }
}
