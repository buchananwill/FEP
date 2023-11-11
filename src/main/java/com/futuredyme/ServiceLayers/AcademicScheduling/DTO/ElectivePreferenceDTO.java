package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;

public record ElectivePreferenceDTO(
        Long partyId,
        String name,
        String uuid,
        Integer preferencePosition,
        Long assignedCarouselId,
        boolean isActive) {

    public static ElectivePreferenceDTO extract(ServiceProductCycleOrderItem serviceProductCycleOrderItem) {
        Long extractedPartyId = serviceProductCycleOrderItem.getElectiveRanking().getServiceUser().getPartyAssignedToRole().getParty_id();
        String courseUUID = serviceProductCycleOrderItem.getserviceProductCycleSchema().getServiceProductCycleSchemaId().toString();
        String electiveDescription = ElectiveDTO.getElectiveDescription(serviceProductCycleOrderItem.getserviceProductCycleSchema());
        Integer extractedPreferencePosition = serviceProductCycleOrderItem.getPreferencePosition();
        Carousel extractedCarouselAssignment = serviceProductCycleOrderItem.getAssignedCarousel();
        Long assignedCarousel = null;
        if (extractedCarouselAssignment==null) assignedCarousel = -1L;
        else assignedCarousel = extractedCarouselAssignment.getCarouselId();

        return new ElectivePreferenceDTO(extractedPartyId, electiveDescription, courseUUID, extractedPreferencePosition, assignedCarousel, serviceProductCycleOrderItem.isActive());
    }
}
