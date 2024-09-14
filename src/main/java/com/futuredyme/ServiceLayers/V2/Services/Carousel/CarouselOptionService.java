package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.ServiceLayers.Repositories.CarouselRepository;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class CarouselOptionService extends AbstractBiIntersectionService<CarouselOption, CarouselOptionDto, Carousel, Long, WorkProjectSeriesSchema, Long> {

    private final CarouselOptionRepository carouselOptionRepository;

    private final CarouselRepository carouselRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public CarouselOptionService(CarouselOptionRepository carouselOptionRepository, CarouselRepository carouselRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.carouselOptionRepository = carouselOptionRepository;
        this.carouselRepository = carouselRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOption> getSpecificationExecutor() {
        return carouselOptionRepository;
    }

    @Override
    protected PatchFromDto<CarouselOption, CarouselOptionDto> getPatchingFunction() {
        return ((carouselOption, carouselOptionDto) -> carouselOption);
    }

    @Override
    protected JpaRepository<CarouselOption, Long> getRepository() {
        return carouselOptionRepository;
    }

    @Override
    protected BiFunction<WorkProjectSeriesSchema, Carousel, CarouselOption> getIntersectionMapper() {
        return ((workProjectSeriesSchema, carousel) -> {throw new UnsupportedOperationException("Refactoring...");});
    }

    @Override
    protected JpaRepository<Carousel, Long> getRowEntityUJpaRepository() {
        return carouselRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, Long> getColumnEntityJpaRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected Predicate<CarouselOptionDto> getSaveTransientEntityPredicate() {
        return carouselOptionDto -> true;
    }

    @Override
    public void deleteEntitiesFromIdList(List<Long> idList) {

        super.deleteEntitiesFromIdList(idList);
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkProjectSeriesSchema.CAMEL_CASE;
    }

    @Override
    protected String getEntityAFieldName() {
        return Carousel.CAMEL_CASE;
    }


    @Transactional
    public void deleteEntitiesInList(List<CarouselOption> carouselOptions) {
        carouselOptions.forEach(CarouselOption::prepareToRemove);
        List<Long> list = carouselOptions.stream().map(CarouselOption::getId).toList();
        this.deleteEntitiesFromIdList(list);
        getRepository().flush();
    }

    public List<CarouselOption> saveAll(List<CarouselOption> carouselOptionList) {
        return getRepository().saveAll(carouselOptionList);
    }
}
