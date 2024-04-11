package com.futuredyme.ServiceLayers.V2.Services.Carousels;

import com.futuredyme.Dto.Generic.Secondary.CarouselGroupOptionDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class CarouselGroupOptionServiceBiBi extends AbstractBiIntersectionService<CarouselGroupOption, CarouselGroupOptionDto, CarouselGroup, UUID, WorkProjectSeriesSchema, UUID> {

    private final CarouselGroupOptionRepository carouselGroupOptionRepository;

    private final CarouselGroupRepository carouselGroupRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public CarouselGroupOptionServiceBiBi(CarouselGroupOptionRepository carouselGroupOptionRepository, CarouselGroupRepository carouselGroupRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.carouselGroupOptionRepository = carouselGroupOptionRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Override
    protected PatchFromDto<CarouselGroupOption, CarouselGroupOptionDto> getPuttingFunction() {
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
    protected BiFunction<WorkProjectSeriesSchema, CarouselGroup, CarouselGroupOption> getIntersectionMapper() {
        return ((workProjectSeriesSchema, carouselGroup) -> new CarouselGroupOption(carouselGroup, workProjectSeriesSchema));
    }

    @Override
    protected JpaRepository<CarouselGroup, UUID> getRowEntityUJpaRepository() {
        return carouselGroupRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getColumnEntityJpaRepository() {
        return workProjectSeriesSchemaRepository;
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
    protected String getEntityAFieldName() {
        return CarouselGroupOption.ENTITY_A;
    }

}
