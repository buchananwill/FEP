package com.futuredyme.ServiceLayers.V2.Services.Carousels;

import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselRepository;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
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
public class CarouselService extends AbstractCollectionBatchService<
        Carousel,
        UUID,
        CarouselOption,
        WorkProjectSeriesSchema,
        UUID,
        CarouselDto> {

    @Override
    protected JpaSpecificationExecutor<Carousel> getSpecificationExecutor() {
        return carouselRepository;
    }

    private final CarouselRepository carouselRepository;

    private final CarouselGroupService carouselGroupService;

    private final CarouselOptionRepository carouselOptionRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public CarouselService(CarouselRepository carouselRepository, CarouselGroupService carouselGroupService, CarouselOptionRepository carouselOptionRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.carouselRepository = carouselRepository;
        this.carouselGroupService = carouselGroupService;
        this.carouselOptionRepository = carouselOptionRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaRepository<Carousel, UUID> getRepository() {
        return carouselRepository;
    }

    @Override
    protected Function<CarouselDto, Carousel> getEntityCreationWithoutItemsFunction() {
        return carouselDto -> {
            CarouselGroup referenceById = carouselGroupService.getRepository().getReferenceById(carouselDto.getId());
            return new Carousel(
                    Optional.ofNullable(carouselDto.getId()).orElse(UUID.randomUUID()),
                    referenceById
            );
        };
    }

    @Override
    protected JpaRepository<CarouselOption, Long> getItemRepository() {
        return carouselOptionRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getEntityReferencedRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected BiFunction<Carousel, WorkProjectSeriesSchema, CarouselOption> getCollectionElementItemMapper() {
        return (CarouselOption::new);
    }

    @Override
    protected PatchFromDto<Carousel, CarouselDto> getPutEntityItselfFunction() {
        return (carousel, carouselDto) -> {
            carousel.setName(carouselDto.getName());
            UUID workProjectSeriesSchemaId = carouselDto.getWorkProjectSeriesSchemaId();
            if (workProjectSeriesSchemaId == null) {
                carousel.setWorkProjectSeriesSchema(null);
            } else if (carousel.getWorkProjectSeriesSchema() == null || !carousel.getWorkProjectSeriesSchema().getId().equals(workProjectSeriesSchemaId)) {
                Optional<WorkProjectSeriesSchema> byId = workProjectSeriesSchemaRepository.findById(workProjectSeriesSchemaId);
                WorkProjectSeriesSchema workProjectSeriesSchema = byId.orElseThrow();
                carousel.setWorkProjectSeriesSchema(workProjectSeriesSchema);
            }
            carousel.setCarouselOrdinal(carouselDto.getCarouselOrdinal());
            return carousel;
        };
    }
}
