package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Secondary.CarouselLeanDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselRepository;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.CAROUSEL_WORK_TASK_TYPE;

@Service
public class CarouselGroupService extends AbstractCollectionBatchService<
        CarouselGroup,
        CarouselGroupDto,
        CarouselGroupOption,
        WorkProjectSeriesSchema,
        UUID,
        CarouselGroupOptionDto
        > {

    private final CarouselGroupRepository carouselGroupRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final WorkTaskTypeService workTaskTypeService;

    private final CarouselGroupOptionRepository carouselGroupOptionRepository;

    private final CarouselRepository carouselRepository;

    private final KnowledgeLevelService knowledgeLevelService;
    private final KnowledgeDomainService knowledgeDomainService;

    public CarouselGroupService(CarouselGroupRepository carouselGroupRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkTaskTypeService workTaskTypeService, CarouselGroupOptionRepository carouselGroupOptionRepository, CarouselRepository carouselRepository, KnowledgeLevelService knowledgeLevelService, KnowledgeDomainService knowledgeDomainService) {
        this.carouselGroupRepository = carouselGroupRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workTaskTypeService = workTaskTypeService;
        this.carouselGroupOptionRepository = carouselGroupOptionRepository;
        this.carouselRepository = carouselRepository;
        this.knowledgeLevelService = knowledgeLevelService;
        this.knowledgeDomainService = knowledgeDomainService;
    }


    @Override
    protected PatchFromDto<CarouselGroup, CarouselGroupDto> getPutEntityItselfFunction() {
        return (carouselGroup, carouselGroupDto) -> {
            carouselGroup.setName(carouselGroupDto.getName());
            // Todo: Implement updating the carousels attached to this group.
            return carouselGroup;
        };
    }



    @Override
    protected Function<CarouselGroupDto, CarouselGroup> getEntityCreationWithoutItemsFunction() {
        return dto -> {
            UUID id = dto.getId() == null ? UUID.randomUUID() : dto.getId();
            CarouselGroup carouselGroup = new CarouselGroup(id);
            Optional.ofNullable(dto.getKnowledgeLevel())
                    .map(knowledgeLevelService::getOrCreateEntity)
                    .ifPresent(carouselGroup::setKnowledgeLevel);
            carouselGroup.setName(dto.getName());
            dto.getCarousels().forEach(carouselLeanDto -> {
                UUID carouselId = Optional.ofNullable(carouselLeanDto.getId()).orElse(UUID.randomUUID());
                Carousel carousel = new Carousel(carouselId, carouselGroup);
                KnowledgeLevel knowledgeLevel = carouselGroup.getKnowledgeLevel();
//                List<WorkTaskType> entitiesFromDtoExampleList = workTaskTypeService.getEntitiesFromDtoExampleList(List.of(WorkTaskTypeDto.createDomainNameLevelOrdinalExampleDto(CAROUSEL_WORK_TASK_TYPE, knowledgeLevel.getLevelOrdinal())));
//                WorkTaskType workTaskType = Optional.ofNullable(entitiesFromDtoExampleList.get(0)).orElseThrow();
                WorkTaskType workTaskType = getCarouselWorkTaskType(knowledgeLevel);
                WorkProjectSeriesSchema workProjectSeriesSchema = new WorkProjectSeriesSchema(workTaskType);
                workProjectSeriesSchema.setName(generateCarouselName(carouselGroup));
                carousel.setWorkProjectSeriesSchema(workProjectSeriesSchema);
            });

            return carouselGroup;
        };
    }

    @NotNull
    private static String generateCarouselName(CarouselGroup carouselGroup) {
        return String.format("%s %s - %s", CAROUSEL_WORK_TASK_TYPE, carouselGroup.getCarousels().size(), carouselGroup.getName());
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
    protected JpaSpecificationExecutor<CarouselGroupOption> getItemExecutor() {
        return carouselGroupOptionRepository;
    }

    @Override
    protected Specification<CarouselGroupOption> getCollectionIdItemSpecification(List<UUID> idList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("carouselGroup").get("id"), idList);
    }

    @Override
    protected Specification<CarouselGroup> createSpecFromDto(CarouselGroupDto carouselGroupDto) {
        Integer nullableInteger = Optional.ofNullable(carouselGroupDto.getKnowledgeLevel()).map(KnowledgeLevelDto::getLevelOrdinal).orElse(null);
        return SpecificationUtils.createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), nullableInteger);
    }

    @Override
    protected JpaRepository<CarouselGroupOption, Long> getItemRepository() {
        return carouselGroupOptionRepository;
    }

    @Override
    protected BiFunction<CarouselGroup, WorkProjectSeriesSchema, CarouselGroupOption> getCollectionElementItemMapper() {
        return CarouselGroupOption::new;
    }

    @Override
    protected Function<Map<CarouselGroup, List<CarouselGroupOption>>, List<CarouselGroupDto>> getMapToDtoListFunction() {
        return (carouselGroupListMap -> {
            Set<CarouselGroup> carouselGroups = carouselGroupListMap.keySet();
            Set<UUID> uuidSet = carouselGroups.stream().map(CarouselGroup::getId).collect(Collectors.toSet());
            Specification<Carousel> specificationIn = SpecificationUtils.createSpecificationIn(carouselRoot -> carouselRoot.get("carouselGroup").get("id"), uuidSet);
            Map<UUID, List<CarouselLeanDto>> collect = carouselRepository.findAll(specificationIn).stream()
                    .collect(Collectors.groupingBy(carousel -> carousel.getCarouselGroup().getId()))
                    .entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().stream().map(carousel -> new CarouselLeanDto(carousel.getId(), carousel.getCarouselOrdinal())).toList()
                    ));
            return carouselGroups.stream().map(carouselGroup -> new CarouselGroupDto(
                    carouselGroup.getId(),
                    carouselGroup.getName(),
                    collect.get(carouselGroup.getId()),
                    carouselGroupListMap.get(carouselGroup).stream().map(CarouselGroupOption::convertToDto).toList(),
                    carouselGroup.getKnowledgeLevel().convertToDto()
            )).toList();
        });
    }

    private WorkTaskType getCarouselWorkTaskType(KnowledgeLevel knowledgeLevel) {
        KnowledgeDomain carouselDomain = knowledgeDomainService.getOrCreateEntity(new KnowledgeDomainDto(null, knowledgeLevel.getServiceCategory().getId(), null, CAROUSEL_WORK_TASK_TYPE));
        WorkTaskTypeDto carouselWorkTaskTypeDto = WorkTaskTypeDto.createCarouselWorkTaskTypeDto(knowledgeLevel, carouselDomain);
        return workTaskTypeService.getOrCreateEntity(carouselWorkTaskTypeDto);
    }
}
