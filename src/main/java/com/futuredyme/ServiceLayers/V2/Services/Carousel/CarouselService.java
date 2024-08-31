package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.cosium.spring.data.jpa.entity.graph.domain2.NamedEntityGraph;
import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.ServiceLayers.Repositories.CarouselRepository;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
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
public class CarouselService extends AbstractCollectionBatchService<
        Carousel,
        CarouselDto,
        CarouselOption,
        WorkProjectSeriesSchema,
        UUID,
        CarouselOptionDto
        > {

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
            CarouselGroup carouselGroup = carouselGroupService.getRepository().findById(carouselDto.getId()).orElseThrow();
            return new Carousel(
                    Optional.ofNullable(carouselDto.getId()).orElse(UUID.randomUUID()),
                    carouselGroup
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
    protected JpaSpecificationExecutor<CarouselOption> getItemExecutor() {
        return carouselOptionRepository;
    }

    @Override
    protected Specification<CarouselOption> getCollectionIdItemSpecification(List<UUID> idList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("carousel").get("id"), idList);
    }

    @Override
    protected BiFunction<Carousel, WorkProjectSeriesSchema, CarouselOption> getCollectionElementItemMapper() {
        return (CarouselOption::new);
    }

    @Override
    public @NotNull List<Carousel> getEntitiesByIdList(Collection<UUID> idSet) {
        Iterable<Carousel> allById = carouselRepository.findAllById(idSet, NamedEntityGraph.loading(Carousel.GRAPH_CAROUSEL_WITH_ASSOCIATED_OPTIONS));
        List<Carousel> response = new ArrayList<>();
        allById.forEach(response::add);
        return response;
    }

    @Override
    protected PatchFromDto<Carousel, CarouselDto> getPutEntityItselfFunction() {
        return (carousel, carouselDto) -> {
            carousel.setName(carouselDto.getName());
            carousel.setCarouselOrdinal(carouselDto.getCarouselOrdinal());
            return carousel;
        };
    }

    @Override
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
