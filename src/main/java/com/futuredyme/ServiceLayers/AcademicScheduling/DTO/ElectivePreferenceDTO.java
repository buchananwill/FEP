package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;

public record ElectivePreferenceDTO(
        // Of the service user role:
        Integer userRoleId,
        // Of the course:
        String name,
        String uuid,
        // Of the preference:
        Integer preferencePosition,
        Integer assignedCarouselOptionId,
        boolean isActive) {

    public static ElectivePreferenceDTO extract(ServiceProductCycleOrderItem serviceProductCycleOrderItem) {
        Integer extractedPartyId = serviceProductCycleOrderItem.getServiceProductCycleOrder().getServiceUser().getId();
        String courseUUID = serviceProductCycleOrderItem.getserviceProductCycleSchema().getId().toString();
        String electiveDescription = ElectiveDTO.getElectiveDescription(serviceProductCycleOrderItem.getserviceProductCycleSchema().getServiceProductType());
        Integer extractedPreferencePosition = serviceProductCycleOrderItem.getPreferencePosition();

        Integer assignedCarouselOption = serviceProductCycleOrderItem.hasAssignedCarousel() ? serviceProductCycleOrderItem.getCarouselOption().getId() : -1;

        return new ElectivePreferenceDTO(extractedPartyId, electiveDescription, courseUUID, extractedPreferencePosition, assignedCarouselOption, serviceProductCycleOrderItem.isActive());
    }
}
