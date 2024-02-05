package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import java.util.List;

public record BikeComponentDto(
        String componentName,
        List<WorkTaskTypeDto> componentTasks
) {

}
