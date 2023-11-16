package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;

public record ElectivePreferenceDTO(
        Integer partyId,
        String name,
        String uuid,
        Integer preferencePosition,
        Integer assignedCarouselId,
        boolean isActive) {

    public static ElectivePreferenceDTO extract(ServiceProductCycleOrderItem serviceProductCycleOrderItem) {
        Integer extractedPartyId = serviceProductCycleOrderItem.getElectiveRanking().getServiceUser().getPartyAssignedToRole().getId();
        String courseUUID = serviceProductCycleOrderItem.getserviceProductCycleSchema().getId().toString();
        String electiveDescription = ElectiveDTO.getElectiveDescription(serviceProductCycleOrderItem.getserviceProductCycleSchema());
        Integer extractedPreferencePosition = serviceProductCycleOrderItem.getPreferencePosition();
        Carousel extractedCarouselAssignment = serviceProductCycleOrderItem.getAssignedCarousel();
        Integer assignedCarousel = null;
        if (extractedCarouselAssignment==null) assignedCarousel = -1;
        else assignedCarousel = extractedCarouselAssignment.getId();

        return new ElectivePreferenceDTO(extractedPartyId, electiveDescription, courseUUID, extractedPreferencePosition, assignedCarousel, serviceProductCycleOrderItem.isActive());
    }
}
