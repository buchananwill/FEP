package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarouselGroupBatchService extends AbstractBatchService<CarouselGroup, CarouselGroupDto, Long> {
    private final CarouselGroupService carouselGroupService;
    private final CarouselGroupRepository carouselGroupRepository;

    @Override
    public void deleteEntitiesFromIdList(List<Long> idList) {

        List<CarouselGroup> carouselGroups = carouselGroupRepository.findAllById(idList);
        carouselGroupRepository.deleteAll(carouselGroups);
    }

    public CarouselGroupBatchService(CarouselGroupService carouselGroupService,
                                     CarouselGroupRepository carouselGroupRepository) {
        super();
        this.carouselGroupService = carouselGroupService;
        this.carouselGroupRepository = carouselGroupRepository;
    }

    @Override
    protected AbstractBaseService<CarouselGroup, CarouselGroupDto, Long> getAbstractBaseService() {
        return carouselGroupService;
    }
}
