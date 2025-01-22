package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.ServiceLayers.Repositories.CarouselRepository;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class CarouselOptionService extends AbstractBiIntersectionService<CarouselOption, CarouselOptionDto, Carousel, Long, WorkSchema, Long> {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final CarouselOptionRepository carouselOptionRepository;

    private final CarouselRepository carouselRepository;

    private final WorkSchemaRepository workSchemaRepository;

    public CarouselOptionService(EntityManager entityManager, CarouselOptionRepository carouselOptionRepository, CarouselRepository carouselRepository, WorkSchemaRepository workSchemaRepository) {
        this.entityManager = entityManager;
        this.carouselOptionRepository = carouselOptionRepository;
        this.carouselRepository = carouselRepository;
        this.workSchemaRepository = workSchemaRepository;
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
    protected BiFunction<WorkSchema, Carousel, CarouselOption> getIntersectionMapper() {
        return ((workSchema, carousel) -> {throw new UnsupportedOperationException("Refactoring...");});
    }

    @Override
    protected JpaRepository<Carousel, Long> getRowEntityUJpaRepository() {
        return carouselRepository;
    }

    @Override
    protected JpaRepository<WorkSchema, Long> getColumnEntityJpaRepository() {
        return workSchemaRepository;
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
        return WorkSchema.CAMEL_CASE;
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
