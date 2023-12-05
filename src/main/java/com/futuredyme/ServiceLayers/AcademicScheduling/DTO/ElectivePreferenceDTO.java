package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;

import java.util.Objects;

public final class ElectivePreferenceDTO {
    private final Integer userRoleId;
    private final String courseName;
    private final String courseId;
    private final Integer preferencePosition;
    private final Integer assignedCarouselOptionId;
    private final boolean isActive;

    // Add a comment to force a commit.
    public ElectivePreferenceDTO(
            // Of the service user role:
            Integer userRoleId,
            // Of the course:
            String name,
            String courseId,
            // Of the preference:
            Integer preferencePosition,
            Integer assignedCarouselOptionId,
            boolean isActive) {
        this.userRoleId = userRoleId;
        this.courseName = name;
        this.courseId = courseId;
        this.preferencePosition = preferencePosition;
        this.assignedCarouselOptionId = assignedCarouselOptionId;
        this.isActive = isActive;
    }

    public static ElectivePreferenceDTO extract(ServiceProductCycleOrderItem serviceProductCycleOrderItem) {
        Integer extractedPartyId = serviceProductCycleOrderItem.getServiceProductCycleOrder().getServiceUser().getId();
        String courseUUID = serviceProductCycleOrderItem.getserviceProductCycleSchema().getId().toString();
        String electiveDescription = ElectiveDTO.getSubjectDescription(serviceProductCycleOrderItem.getserviceProductCycleSchema().getServiceProductType());
        Integer extractedPreferencePosition = serviceProductCycleOrderItem.getPreferencePosition();

        Integer assignedCarouselOption = serviceProductCycleOrderItem.hasAssignedCarousel() ? serviceProductCycleOrderItem.getCarouselOption().getId() : -1;

        return new ElectivePreferenceDTO(extractedPartyId, electiveDescription, courseUUID, extractedPreferencePosition, assignedCarouselOption, serviceProductCycleOrderItem.isActive());
    }

    public Integer getUserRoleId() {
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

    public Integer getAssignedCarouselOptionId() {
        return assignedCarouselOptionId;
    }

    public boolean getIsActive() {
        return isActive;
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
                this.isActive == that.getIsActive();
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRoleId, courseName, courseId, preferencePosition, assignedCarouselOptionId, isActive);
    }

    @Override
    public String toString() {
        return "ElectivePreferenceDTO[" +
                "userRoleId=" + userRoleId + ", " +
                "name=" + courseName + ", " +
                "courseId=" + courseId + ", " +
                "preferencePosition=" + preferencePosition + ", " +
                "assignedCarouselOptionId=" + assignedCarouselOptionId + ", " +
                "isActive=" + isActive + ']';
    }

}
