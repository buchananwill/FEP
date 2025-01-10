package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

@Service
public class CarouselGroupOptionService extends AbstractBiIntersectionService<CarouselGroupOption, CarouselGroupOptionDto, CarouselGroup, Long, WorkSchema, Long> {

    private final CarouselGroupOptionRepository carouselGroupOptionRepository;

    private final CarouselGroupRepository carouselGroupRepository;

    private final WorkSchemaRepository workSchemaRepository;

    public CarouselGroupOptionService(CarouselGroupOptionRepository carouselGroupOptionRepository, CarouselGroupRepository carouselGroupRepository, WorkSchemaRepository workSchemaRepository) {
        this.carouselGroupOptionRepository = carouselGroupOptionRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.workSchemaRepository = workSchemaRepository;
    }

    @Override
    protected PatchFromDto<CarouselGroupOption, CarouselGroupOptionDto> getPatchingFunction() {
        return (entity, dto) -> entity;
    }

    @Override
    protected JpaSpecificationExecutor<CarouselGroupOption> getSpecificationExecutor() {
        return carouselGroupOptionRepository;
    }

    @Override
    protected JpaRepository<CarouselGroupOption, Long> getRepository() {
        return carouselGroupOptionRepository;
    }

    @Override
    protected BiFunction<WorkSchema, CarouselGroup, CarouselGroupOption> getIntersectionMapper() {
        return ((workProjectSeriesSchema, carouselGroup) -> carouselGroup.addItem(workProjectSeriesSchema));
    }

    @Override
    protected JpaRepository<CarouselGroup, Long> getRowEntityUJpaRepository() {
        return carouselGroupRepository;
    }

    @Override
    protected JpaRepository<WorkSchema, Long> getColumnEntityJpaRepository() {
        return workSchemaRepository;
    }

    @Override
    protected Predicate<CarouselGroupOptionDto> getSaveTransientEntityPredicate() {
        return carouselGroupOptionDto -> true;
    }

    @Override
    protected String getEntityBFieldName() {
        return CarouselGroupOption.ENTITY_B;
    }

    @Override
    protected Function<CarouselGroupOptionDto, CarouselGroupOption> getEntityCreationFunction() {
        return (dto) -> {
            CarouselGroup carouselGroup = carouselGroupRepository.findById(dto.getCarouselGroupId())
                    .orElseThrow();
            WorkSchema workSchema = workSchemaRepository.findById(dto.getWorkProjectSeriesSchemaId()).orElseThrow();
            return carouselGroup.addItem(workSchema);
        };
    }

    protected String getEntityAFieldName() {
        return CarouselGroupOption.ENTITY_A;
    }

}
