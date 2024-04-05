package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;

import java.util.List;
import java.util.UUID;

public class CarouselGroupOptionService implements CollectionService<CarouselGroup, CarouselGroupDto, UUID, CarouselGroupOption, WorkProjectSeriesSchema> {
    @Override
    public CarouselGroupDto getDtoById(UUID id) {
        return null;
    }

    @Override
    public CarouselGroupDto createEntity(CarouselGroupDto entityDto) {
        return null;
    }

    @Override
    public CarouselGroupDto updateEntity(UUID id, CarouselGroupDto carouselGroupDto) {
        return null;
    }

    @Override
    public void deleteEntity(UUID id) {

    }

}
