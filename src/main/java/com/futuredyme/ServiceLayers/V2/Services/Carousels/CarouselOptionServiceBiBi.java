package com.futuredyme.ServiceLayers.V2.Services.Carousels;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Dto.Generic.Secondary.CarouselOptionDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselRepository;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class CarouselOptionServiceBiBi extends AbstractBiIntersectionService<CarouselOption, CarouselOptionDto, Carousel, UUID, WorkProjectSeriesSchema, UUID> {

    private final CarouselOptionRepository carouselOptionRepository;

    private final CarouselRepository carouselRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public CarouselOptionServiceBiBi(CarouselOptionRepository carouselOptionRepository, CarouselRepository carouselRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.carouselOptionRepository = carouselOptionRepository;
        this.carouselRepository = carouselRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOption> getSpecificationExecutor() {
        return carouselOptionRepository;
    }

    @Override
    protected PatchFromDto<CarouselOption, CarouselOptionDto> getPuttingFunction() {
        return ((carouselOption, carouselOptionDto) -> carouselOption);
    }

    @Override
    protected JpaRepository<CarouselOption, Long> getRepository() {
        return carouselOptionRepository;
    }

    @Override
    protected BiFunction<WorkProjectSeriesSchema, Carousel, CarouselOption> getIntersectionMapper() {
        return ((workProjectSeriesSchema, carousel) -> new CarouselOption(carousel, workProjectSeriesSchema));
    }

    @Override
    protected JpaRepository<Carousel, UUID> getRowEntityUJpaRepository() {
        return carouselRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getColumnEntityJpaRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected Predicate<CarouselOptionDto> getSaveTransientEntityPredicate() {
        return carouselOptionDto -> true;
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkProjectSeriesSchema.CAMEL_CASE;
    }

    @Override
    protected String getEntityAFieldName() {
        return Carousel.CAMEL_CASE;
    }


}
