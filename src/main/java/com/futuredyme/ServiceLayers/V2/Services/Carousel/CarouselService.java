package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.cosium.spring.data.jpa.entity.graph.domain2.NamedEntityGraph;
import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Factory;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class CarouselService extends AbstractBaseService<
        Carousel,
        CarouselDto,
        Long
        > {

    private final WorkSchemaNodeRepository workSchemaNodeRepository;

    @Override
    protected JpaSpecificationExecutor<Carousel> getSpecificationExecutor() {
        return carouselRepository;
    }

    private final CarouselRepository carouselRepository;

    private final CarouselGroupService carouselGroupService;

    private final CarouselOptionRepository carouselOptionRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public CarouselService(CarouselRepository carouselRepository, CarouselGroupService carouselGroupService, CarouselOptionRepository carouselOptionRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkSchemaNodeRepository workSchemaNodeRepository) {
        this.carouselRepository = carouselRepository;
        this.carouselGroupService = carouselGroupService;
        this.carouselOptionRepository = carouselOptionRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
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
                List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaRepository.findAllById(elementIdSet);
                workProjectSeriesSchemaList.forEach(workProjectSeriesSchema -> {
                    Factory.create(stringToNode, carousel, workProjectSeriesSchema);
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
