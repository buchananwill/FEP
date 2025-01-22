package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Factory;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

@Service
public class CarouselService extends AbstractBaseService<
        Carousel,
        CarouselDto
        > {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final WorkSchemaNodeRepository workSchemaNodeRepository;

    @Override
    protected JpaSpecificationExecutor<Carousel> getSpecificationExecutor() {
        return carouselRepository;
    }

    private final CarouselRepository carouselRepository;

    private final CarouselGroupService carouselGroupService;

    private final WorkSchemaRepository workSchemaRepository;

    public CarouselService(EntityManager entityManager, CarouselRepository carouselRepository, CarouselGroupService carouselGroupService, WorkSchemaRepository workSchemaRepository, WorkSchemaNodeRepository workSchemaNodeRepository) {
        this.entityManager = entityManager;
        this.carouselRepository = carouselRepository;
        this.carouselGroupService = carouselGroupService;
        this.workSchemaRepository = workSchemaRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
    }

    @Override
    protected Function<CarouselDto, Carousel> getEntityCreateAndSaveFunction() {
        return (carouselDto -> {
            return getEntityCreationFunction().apply(carouselDto);
        });
    }

    @Override
    protected Function<CarouselDto, Carousel> getEntityCreationFunction() {
        Function<String, WorkSchemaNode> stringToNode = (String string) -> Factory.getWorkSchemaNode(workSchemaNodeRepository, string);
            return carouselDto -> {
            CarouselGroup carouselGroup = carouselGroupService.getRepository().findById(carouselDto.getId()).orElseThrow();
                Carousel carousel = Factory.create(stringToNode, carouselGroup, carouselDto.getCarouselOrdinal());
                Set<Long> elementIdSet = carouselDto.getElementIdSet();
                List<WorkSchema> workSchemaList = workSchemaRepository.findAllById(elementIdSet);
                workSchemaList.forEach(workSchema -> {
                    Factory.create(stringToNode, carousel, workSchema);
                });
                return carousel;
            };
    }

    @Override
    protected PatchFromDto<Carousel, CarouselDto> getPatchingFunction() {
        return (carousel, carouselDto) -> {
            carousel.setName(carouselDto.getName());
            carousel.setCarouselOrdinal(carouselDto.getCarouselOrdinal());
            return carousel;
        };
    }

    @Override
    protected JpaRepository<Carousel, Long> getRepository() {
        return carouselRepository;
    }



    protected Function<Map<Carousel, List<CarouselOption>>, List<CarouselDto>> getMapToDtoListFunction() {
        return map -> map.keySet().stream().map(carousel -> new CarouselDto(
                carousel.getId(),
                carousel.getName(),
                carousel.getCarouselOrdinal(),
                carousel.getCarouselGroup().getId(),
                map.get(carousel).stream().map(CarouselOption::convertToDto).toList()
        )).toList();
    }
}
