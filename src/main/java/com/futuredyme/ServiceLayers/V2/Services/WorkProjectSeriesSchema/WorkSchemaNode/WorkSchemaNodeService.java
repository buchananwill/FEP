package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.Dto.DataSummaries.WorkSchemaNodeRootTotalDeliveryAllocationRollupDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Dto.mapping.AutoCarouselGroupOptionDtoMapper;
import com.futuredyme.Dto.mapping.AutoCarouselGroupOptionMapper;
import com.futuredyme.Dto.mapping.WorkSchemaNodeManualDefinitionMapper;
import com.futuredyme.Dto.mapping.WorkSchemaNodeRootTotalDeliveryAllocationRollupMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoNodeType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository;
import com.futuredyme.Sandbox.RecordInputSource;
import com.futuredyme.Sandbox.SchoolGenerators.UpwardsRecursingHierarchyCreator;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselGroupService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOptionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkSchemaNodeService extends AbstractBaseService<WorkSchemaNode, WorkSchemaNodeDto, Long> {

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final CarouselGroupService carouselGroupService;

    private final CarouselOptionService carouselOptionService;

    private final KnowledgeDomainService knowledgeDomainService;

    private final KnowledgeLevelService knowledgeLevelService;

    private final CarouselService carouselService;

    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository workSchemaNodeRootTotalDeliveryAllocationRollupRepository;
    private final WorkSchemaNodeRootTotalDeliveryAllocationRollupMapper workSchemaNodeRootTotalDeliveryAllocationRollupMapper;
    private final WorkSchemaNodeManualDefinitionRepository workSchemaNodeManualDefinitionRepository;
    private final WorkSchemaNodeManualDefinitionMapper workSchemaNodeManualDefinitionMapper;
    private final AutoCarouselGroupOptionRepository autoCarouselGroupOptionRepository;
    private final AutoCarouselGroupOptionMapper autoCarouselGroupOptionMapper;
    private final CarouselGroupRepository carouselGroupRepository;
    private final CarouselRepository carouselRepository;
    private final AutoCarouselGroupOptionDtoMapper autoCarouselGroupOptionDtoMapper;

    public WorkSchemaNodeService(WorkProjectSeriesSchemaService workProjectSeriesSchemaService, CarouselGroupService carouselGroupService, CarouselOptionService carouselOptionService, KnowledgeDomainService knowledgeDomainService, KnowledgeLevelService knowledgeLevelService, CarouselService carouselService, WorkSchemaNodeRepository workSchemaNodeRepository,
                                 WorkSchemaNodeRootTotalDeliveryAllocationRollupRepository workSchemaNodeRootTotalDeliveryAllocationRollupRepository,
                                 WorkSchemaNodeRootTotalDeliveryAllocationRollupMapper workSchemaNodeRootTotalDeliveryAllocationRollupMapper,
                                 WorkSchemaNodeManualDefinitionRepository workSchemaNodeManualDefinitionRepository,
                                 WorkSchemaNodeManualDefinitionMapper workSchemaNodeManualDefinitionMapper,
                                 AutoCarouselGroupOptionRepository autoCarouselGroupOptionRepository,
                                 AutoCarouselGroupOptionMapper autoCarouselGroupOptionMapper,
                                 CarouselGroupRepository carouselGroupRepository,
                                 CarouselRepository carouselRepository,
                                 AutoCarouselGroupOptionDtoMapper autoCarouselGroupOptionDtoMapper) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.carouselGroupService = carouselGroupService;
        this.carouselOptionService = carouselOptionService;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.carouselService = carouselService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workSchemaNodeRootTotalDeliveryAllocationRollupRepository = workSchemaNodeRootTotalDeliveryAllocationRollupRepository;
        this.workSchemaNodeRootTotalDeliveryAllocationRollupMapper = workSchemaNodeRootTotalDeliveryAllocationRollupMapper;
        this.workSchemaNodeManualDefinitionRepository = workSchemaNodeManualDefinitionRepository;
        this.workSchemaNodeManualDefinitionMapper = workSchemaNodeManualDefinitionMapper;
        this.autoCarouselGroupOptionRepository = autoCarouselGroupOptionRepository;
        this.autoCarouselGroupOptionMapper = autoCarouselGroupOptionMapper;
        this.carouselGroupRepository = carouselGroupRepository;
        this.carouselRepository = carouselRepository;
        this.autoCarouselGroupOptionDtoMapper = autoCarouselGroupOptionDtoMapper;
    }

    @Transactional(readOnly = true)
    public List<WorkSchemaNode> getEntitiesWithSelfParentAndNoAssignment() {
        return workSchemaNodeRepository.findNodesWithOneParentAndExactAssignmentCount(0);
    }

    @Transactional(readOnly = true)
    public List<WorkSchemaNodeDto> getDtoListWithSelfParentAndNoAssignment() {
        return getEntitiesWithSelfParentAndNoAssignment()
                .stream()
                .map(WorkSchemaNode::convertToDto)
                .toList();
    }


    @Override
    protected Function<WorkSchemaNodeDto, WorkSchemaNode> getEntityCreationFunction() {
        return (dto) -> {
            Function<WorkSchemaNodeDto, WorkSchemaNode> factory = getWorkSchemaNodeDtoWorkSchemaNodeFunction(dto);
            WorkSchemaNode workSchemaNode = factory.apply(dto);

            if (workSchemaNode == null) throw new IllegalArgumentException("Dto did not supply a suitable constructor argument for a WorkSchemaNode");

            getPatchingFunction().apply(workSchemaNode, dto);

            return workSchemaNode;
        };
    }

    private @NotNull Function<WorkSchemaNodeDto, WorkSchemaNode> getWorkSchemaNodeDtoWorkSchemaNodeFunction(WorkSchemaNodeDto dto) {
        Function<WorkSchemaNodeDto, WorkSchemaNode> factory =
                dto.getWorkProjectSeriesSchemaId() != null ? new WorkSchemaNodeFactory<>(WorkSchemaNodeDto::getWorkProjectSeriesSchemaId, workProjectSeriesSchemaService::getEntityById, WorkSchemaNode::new)
                        : dto.getCarouselGroupId() != null ? new WorkSchemaNodeFactory<>(WorkSchemaNodeDto::getCarouselGroupId, carouselGroupService::getEntityById, WorkSchemaNode::new)
                        : dto.getCarouselId() != null ? new WorkSchemaNodeFactory<>(WorkSchemaNodeDto::getCarouselId, carouselService::getEntityById, WorkSchemaNode::new)
                        : dto.getCarouselOptionId() != null ? new WorkSchemaNodeFactory<>(WorkSchemaNodeDto::getCarouselOptionId, carouselOptionService::getEntityById, WorkSchemaNode::new)
                        : dto.getName() != null ? new WorkSchemaNodeFactory<>(WorkSchemaNodeDto::getName, Function.identity(), WorkSchemaNode::new)
                        : new WorkSchemaNodeFactory<>(lambdaDto -> true, Function.identity(), WorkSchemaNode::new); // Fallback using the default of allowBundle = true
//        if (factory == null)
//            throw new IllegalArgumentException("Dto did not supply a suitable constructor argument for a WorkSchemaNode");
        return factory;
    }

    public List<WorkSchemaNodeRootTotalDeliveryAllocationRollupDto> getRootNodesWithRollUps() {
        return workSchemaNodeRootTotalDeliveryAllocationRollupRepository.findAll()
                .stream()
                .map(workSchemaNodeRootTotalDeliveryAllocationRollupMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<WorkSchemaNodeManualDefinitionDto> getManualDefinitions() {
        return workSchemaNodeManualDefinitionRepository.findAll()
                .stream()
                .map(workSchemaNodeManualDefinitionMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<AutoCarouselGroupOptionDto> getAutoCarouselGroupOptions() {
        return autoCarouselGroupOptionRepository.findAll()
                .stream()
                .map(autoCarouselGroupOptionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public boolean postManualDefinitions(List<WorkSchemaNodeManualDefinitionDto> manualDefinitionDtoList) {
        Set<WorkSchemaNodeManualDefinitionDto> dtoSet = new HashSet<>(manualDefinitionDtoList);
        Map<String, WorkSchemaNodeManualDefinitionDto> nameToDtoMap = MappingFunctions.getNameToEntityMap(manualDefinitionDtoList);
        Map<WorkSchemaNodeManualDefinitionDto, Set<WorkSchemaNodeManualDefinitionDto>> dtoToParentSetMap = dtoSet.stream().collect(Collectors.toMap(
                Function.identity(),
                dto -> nameToDtoMap.containsKey(dto.parentNodeName()) ? Set.of(nameToDtoMap.get(dto.parentNodeName())) : new HashSet<>()
        ));

        UpwardsRecursingHierarchyCreator<WorkSchemaNodeManualDefinitionDto, WorkSchemaNode> hierarchyCreator = new UpwardsRecursingHierarchyCreator<>(
                WorkSchemaNodeService::createWorkSchemaNodeFromManualDefinition,
                workSchemaNodeRepository::saveAllAndFlush
        );
        Map<WorkSchemaNodeManualDefinitionDto, WorkSchemaNode> dtoToEntityMap = hierarchyCreator.createHierarchy(new RecordInputSource<>(dtoSet, dtoToParentSetMap));
        Map<String, WorkSchemaNode> nameToWorkSchemaNodeMap = MappingFunctions.replaceKeysKeepValues(dtoToEntityMap, WorkSchemaNodeManualDefinitionDto::name);

        workProjectSeriesSchemaService.assignSchemasToNodes(manualDefinitionDtoList, nameToWorkSchemaNodeMap);

        List<CarouselGroup> carouselGroups = manualDefinitionDtoList.stream()
                .filter(dto -> dto.auto().equals(AutoNodeType.CAROUSEL_GROUP))
                .map(dto -> nameToWorkSchemaNodeMap.get(dto.name()))
                .map(CarouselGroup::new)
                .toList();
        carouselGroupRepository.saveAllAndFlush(carouselGroups);

        List<Carousel> carousels = manualDefinitionDtoList.stream()
                .filter(dto -> dto.auto().equals(AutoNodeType.CAROUSEL))
                .map(dto -> {
                    WorkSchemaNode workSchemaNode = nameToWorkSchemaNodeMap.get(dto.name());
                    WorkSchemaNode carouselGroupParent = nameToWorkSchemaNodeMap.get(dto.parentNodeName());
                    return carouselGroupParent.getCarouselGroup().addCarousel(workSchemaNode);
                })
                .toList();
        carouselRepository.saveAllAndFlush(carousels);

        workSchemaNodeRepository.flush();

        return true;
    }

    private static @NotNull WorkSchemaNode createWorkSchemaNodeFromManualDefinition(WorkSchemaNodeManualDefinitionDto workSchemaNodeManualDefinitionDto) {
        WorkSchemaNode workSchemaNode = new WorkSchemaNode(workSchemaNodeManualDefinitionDto.name());
        workSchemaNode.setChildrenAs(workSchemaNodeManualDefinitionDto.childrenAs());
        workSchemaNode.setPriority(workSchemaNodeManualDefinitionDto.priority());
        workSchemaNode.setDominanceFactor(workSchemaNodeManualDefinitionDto.dominanceFactor());
        return workSchemaNode;
    }

    @Transactional
    public Boolean postAutoCarouselGroupOptions(List<AutoCarouselGroupOptionDto> autoCarouselGroupOptionDtos) {
        Set<String> carouselGroupNames = autoCarouselGroupOptionDtos.stream()
                .map(AutoCarouselGroupOptionDto::carouselGroupName)
                .collect(Collectors.toSet());
        Map<String, CarouselGroup> carouselGroupMap = MappingFunctions.getNameToEntityMap(carouselGroupRepository.findByNameIn(carouselGroupNames));
        Map<AutoCarouselGroupOptionDto, WorkProjectSeriesSchemaSummaryId> optionToWpssSummaryId = autoCarouselGroupOptionDtos.stream().collect(Collectors.toMap(
                Function.identity(),
                autoCarouselGroupOptionDtoMapper::toWorkProjectSchemaSeriesSummaryId
        ));
        Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> summaryIdToWpssMap = workProjectSeriesSchemaService.getSummaryIdToWpssMap(new HashSet<>(optionToWpssSummaryId.values()));
        Map<AutoCarouselGroupOptionDto, WorkProjectSeriesSchema> autoDtoToSchemaMap = MappingFunctions.joinMapsOnValueGoesToKey(optionToWpssSummaryId, summaryIdToWpssMap);
        Set<AutoCarouselGroupOptionDto> notDone = new HashSet<>();
        autoCarouselGroupOptionDtos.forEach(dto -> {
            Optional.ofNullable(autoDtoToSchemaMap.get(dto)).ifPresentOrElse(
                    schema -> carouselGroupMap.get(dto.carouselGroupName()).addItem(schema),
                    () -> notDone.add(dto)
            );
        });
        Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> fromSummaryIdCollection = workProjectSeriesSchemaService.createFromSummaryIdCollection(notDone.stream().map(optionToWpssSummaryId::get).collect(Collectors.toSet()));
        notDone.forEach(dto -> {
            CarouselGroup carouselGroup = carouselGroupMap.get(dto.carouselGroupName());
            WorkProjectSeriesSchema schema = fromSummaryIdCollection.get(optionToWpssSummaryId.get(dto));
            carouselGroup.addItem(schema);
        });
        carouselGroupRepository.flush();
        return true;
    }


    private record WorkSchemaNodeFactory<T, U>(Function<WorkSchemaNodeDto, T> dtoTFunction,
                                               Function<T, U> dtoParameterToConstructorParameter,
                                               Function<U, WorkSchemaNode> uWorkSchemaNodeFunction) implements Function<WorkSchemaNodeDto, WorkSchemaNode> {

        @Override
            public WorkSchemaNode apply(WorkSchemaNodeDto workSchemaNodeDto) {
                return dtoTFunction
                        .andThen(dtoParameterToConstructorParameter)
                        .andThen(uWorkSchemaNodeFunction)
                        .apply(workSchemaNodeDto);
            }
        }

    @Override
    protected PatchFromDto<WorkSchemaNode, WorkSchemaNodeDto> getPatchingFunction() {
        return ((workSchemaNode, dto) -> {
            if (dto.getName() != null) workSchemaNode.setName(dto.getName());
            if (dto.getPriority() != null) workSchemaNode.setPriority(dto.getPriority());
            if (dto.getChildrenAs() != null) workSchemaNode.setChildrenAs(dto.getChildrenAs());
            if (dto.getDominanceFactor() != null) workSchemaNode.setDominanceFactor(dto.getDominanceFactor());
            if (dto.getKnowledgeDomainId() != null) workSchemaNode.setKnowledgeDomain(knowledgeDomainService.getEntityById(dto.getKnowledgeDomainId()));
            if (dto.getKnowledgeLevelId() != null) workSchemaNode.setKnowledgeLevel(knowledgeLevelService.getEntityById(dto.getKnowledgeLevelId()));
            if (dto.getWorkProjectSeriesSchemaId() == null) {
                workSchemaNode.setWorkProjectSeriesSchema(null);
            } else if (Optional.ofNullable(workSchemaNode.getWorkProjectSeriesSchema()).map(WorkProjectSeriesSchema::getId).map(entityId -> !entityId.equals(dto.getWorkProjectSeriesSchemaId())).orElse(true)) {
                WorkProjectSeriesSchema entityById = workProjectSeriesSchemaService.getEntityById(dto.getWorkProjectSeriesSchemaId());
                workSchemaNode.setWorkProjectSeriesSchema(entityById);
            }
            return workSchemaNode;
        });
    }

    @Override
    protected JpaRepository<WorkSchemaNode, Long> getRepository() {
        return this.workSchemaNodeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSchemaNode> getSpecificationExecutor() {
        return this.workSchemaNodeRepository;
    }

    @Override
    protected Specification<WorkSchemaNode> createSpecFromDto(WorkSchemaNodeDto workSchemaNodeDto) {
        Optional<String> name = Optional.ofNullable(workSchemaNodeDto.getName());
        return SpecificationUtils.createSpecificationWithOptional(workSchemaNodeRoot -> workSchemaNodeRoot.get("name"), name);
    }
}
