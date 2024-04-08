package com.futuredyme.ServiceLayers.V2.Services.Carousels;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class CarouselGroupService extends AbstractCollectionBatchService<
        CarouselGroup,
        UUID,
        CarouselGroupOption,
        WorkProjectSeriesSchema,
        UUID,
        CarouselGroupDto
        > {

    private final CarouselGroupRepository carouselGroupRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final CarouselGroupOptionRepository carouselGroupOptionRepository;

    public CarouselGroupService(CarouselGroupRepository carouselGroupRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, CarouselGroupOptionRepository carouselGroupOptionRepository) {
        this.carouselGroupRepository = carouselGroupRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.carouselGroupOptionRepository = carouselGroupOptionRepository;
    }


    @Override
    protected PatchFromDto<CarouselGroup, CarouselGroupDto> getPutEntityItselfFunction() {
        return (carouselGroup, carouselGroupDto) -> {
            carouselGroup.setName(carouselGroupDto.getName());
            return carouselGroup;
        };
    }

    @Override
    protected Function<CarouselGroupDto, CarouselGroup> getEntityCreationWithoutItemsFunction() {
        return dto -> {
            UUID id = dto.getId() == null ? UUID.randomUUID() : dto.getId();
            CarouselGroup carouselGroup = new CarouselGroup(id);
            carouselGroup.setName(dto.getName());
            dto.getCarousels().forEach(carouselLeanDto -> {
                UUID carouselId = Optional.ofNullable(carouselLeanDto.getId()).orElse(UUID.randomUUID());
                new Carousel(carouselId, carouselGroup);
            });
            return carouselGroup;
        };
    }


    @Override
    protected JpaSpecificationExecutor<CarouselGroup> getSpecificationExecutor() {
        return carouselGroupRepository;
    }

    @Override
    protected JpaRepository<CarouselGroup, UUID> getRepository() {
        return carouselGroupRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getEntityReferencedRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaRepository<CarouselGroupOption, Long> getItemRepository() {
        return carouselGroupOptionRepository;
    }

    @Override
    protected BiFunction<CarouselGroup, WorkProjectSeriesSchema, CarouselGroupOption> getCollectionElementItemMapper() {
        return CarouselGroupOption::new;
    }
}
