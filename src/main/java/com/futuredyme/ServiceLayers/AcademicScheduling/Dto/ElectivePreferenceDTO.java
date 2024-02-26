package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOrderItem;
import org.javatozod.GenerateZodSchema;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

@GenerateZodSchema
public final class ElectivePreferenceDTO {
    private final Long userRoleId;
    private final String courseName;
    private final String courseId;
    private final Integer preferencePosition;
    private final Long assignedCarouselOptionId;
    private final Boolean active;

    // Add a comment to force a commit.
    public ElectivePreferenceDTO(
            // Of the service user role:
            Long userRoleId,
            // Of the course:
            String name,
            String courseId,
            // Of the preference:
            Integer preferencePosition,
            Long assignedCarouselOptionId,
            Boolean active) {
        this.userRoleId = userRoleId;
        this.courseName = name;
        this.courseId = courseId;
        this.preferencePosition = preferencePosition;
        this.assignedCarouselOptionId = assignedCarouselOptionId;
        this.active = active;
    }

    public static ElectivePreferenceDTO extract(CarouselOrderItem carouselOrderItem) {
        Long extractedUserId = carouselOrderItem.getCarouselOrder().getUserPartyRole().getId();
        String courseUUID = carouselOrderItem.getserviceProductSeriesSchema().getId().toString();
        String electiveDescription = ElectiveDTO.getSubjectDescription(carouselOrderItem.getserviceProductSeriesSchema().getWorkTaskType());
        Integer extractedPreferencePosition = carouselOrderItem.getPreferencePosition();

        Long assignedCarouselOption = carouselOrderItem.hasAssignedCarousel() ? carouselOrderItem.getCarouselOption().getId() : -1;

        return new ElectivePreferenceDTO(extractedUserId, electiveDescription, courseUUID, extractedPreferencePosition, assignedCarouselOption, carouselOrderItem.isActive());
    }

    public Long getUserRoleId() {
        return userRoleId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseId() {
        return courseId;
    }

    public Integer getPreferencePosition() {
        return preferencePosition;
    }

    public Long getAssignedCarouselOptionId() {
        return assignedCarouselOptionId;
    }

    public Boolean isActive() {
        return active;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ElectivePreferenceDTO) obj;
        return Objects.equals(this.userRoleId, that.getUserRoleId()) &&
                Objects.equals(this.courseName, that.getCourseName()) &&
                Objects.equals(this.courseId, that.getCourseId()) &&
                Objects.equals(this.preferencePosition, that.getPreferencePosition()) &&
                Objects.equals(this.assignedCarouselOptionId, that.getAssignedCarouselOptionId()) &&
                this.active == that.isActive();
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRoleId, courseName, courseId, preferencePosition, assignedCarouselOptionId, active);
    }

    @Override
    public String toString() {
        return "ElectivePreferenceDTO[" +
                "userRoleId=" + userRoleId + ", " +
                "name=" + courseName + ", " +
                "courseId=" + courseId + ", " +
                "preferencePosition=" + preferencePosition + ", " +
                "assignedCarouselOptionId=" + assignedCarouselOptionId + ", " +
                "isActive=" + active + ']';
    }

}
