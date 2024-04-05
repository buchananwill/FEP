package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Services.Utils.IntersectionCollectionHandler;
import com.futuredyme.ServiceLayers.Services.Utils.Patch;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CarouselService {



    private final CarouselGroupOptionRepository carouselGroupOptionRepository;

    private final CarouselGroupRepository carouselGroupRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final IntersectionCollectionHandler<
                CarouselGroup,
                UUID,
                CarouselGroupOption,
                WorkProjectSeriesSchema,
                UUID,
            CarouselGroupDto
            > intersectionCollectionHandler;

    public CarouselService(CarouselGroupOptionRepository carouselGroupOptionRepository, CarouselGroupRepository carouselGroupRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.carouselGroupOptionRepository = carouselGroupOptionRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;

        intersectionCollectionHandler = new IntersectionCollectionHandler<>(
                carouselGroupRepository,
                carouselGroupOptionRepository,
                workProjectSeriesSchemaRepository,
                CarouselGroupOption::new
        );
    }

    @Transactional
    public List<CarouselGroupDto> putCarouselGroups(List<CarouselGroupDto> dtoList) {
        return intersectionCollectionHandler.putCollections(
                dtoList,
                Patch::patchEntityName
        );
    }


}
