package com.futuredyme.REST.AcademicScheduling.DTO;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Specific.Education.ServiceProductCycleOrderItem;

public record ElectivePreferenceDTO(
        Long partyId,
        String courseDescription,
        String courseUUID,
        Integer preferencePosition,
        Integer assignedCarousel) {

    public static ElectivePreferenceDTO extract(ServiceProductCycleOrderItem serviceProductCycleOrderItem) {
        Long extractedPartyId = serviceProductCycleOrderItem.getElectiveRanking().getConsumer().getParty_id();
        String courseUUID = serviceProductCycleOrderItem.getCourse().getServiceProductCycleSchemaId().toString();
        String electiveDescription = ElectiveDTO.getElectiveDescription(serviceProductCycleOrderItem.getCourse());
        Integer extractedPreferencePosition = serviceProductCycleOrderItem.getPreferencePosition();
        Carousel extractedCarouselAssignment = serviceProductCycleOrderItem.getAssignedCarousel();
        Integer assignedCarousel = null;
        if (extractedCarouselAssignment==null) assignedCarousel = -1;
        else if (serviceProductCycleOrderItem.isActive()) assignedCarousel = extractedCarouselAssignment.getCarouselOrdinal();
        else assignedCarousel = -(extractedCarouselAssignment.getCarouselOrdinal());
        return new ElectivePreferenceDTO(extractedPartyId, electiveDescription, courseUUID, extractedPreferencePosition, assignedCarousel);
    }
}
