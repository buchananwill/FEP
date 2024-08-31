package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.CycleSubspanJoinNestedDto;
import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.*;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.*;
import com.futuredyme.ServiceLayers.Repositories.StaticDeliveryAllocationItemRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

@Service
public class WorkSchemaNodeTransformer {
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;
    private final KnowledgeLevelService knowledgeLevelService;
    private final WorkTaskTypeService workTaskTypeService;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;
    private final WorkSchemaNodeService workSchemaNodeService;
    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;
    private final CycleSubspanService cycleSubspanService;
    private final CycleSubspanGroupService cycleSubspanGroupService;
    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;
    private Map<String, WorkTaskType> workTaskTypeMap;
    private KnowledgeLevelSeries knowledgeLevelSeries;
    private Map<String, WorkSchemaNode> workSchemaNodeMap;
    private Map<String, WorkTaskTypeName> workTaskTypeNameMap;
    private Map<String, KnowledgeLevel> levelMap;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private Map<Integer, Map<LocalTime, CycleSubspanWithJoinsListDto>> zicdToTimeToCycleSubspanMapMap;
    private final StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository;
    private final OrganizationTransformer organizationTransformer;

    public WorkSchemaNodeTransformer(KnowledgeLevelSeriesService knowledgeLevelSeriesService, KnowledgeLevelService knowledgeLevelService, WorkTaskTypeService workTaskTypeService, WorkTaskTypeNameRepository workTaskTypeNameRepository, WorkSchemaNodeService workSchemaNodeService, WorkProjectSeriesSchemaService workProjectSeriesSchemaService,
                                     WorkSchemaNodeRepository workSchemaNodeRepository, CycleSubspanService cycleSubspanService, CycleSubspanGroupService cycleSubspanGroupService,
                                     StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository, WorkSchemaNodeGraphService workSchemaNodeGraphService, OrganizationTransformer organizationTransformer) {
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.cycleSubspanService = cycleSubspanService;
        this.cycleSubspanGroupService = cycleSubspanGroupService;
        this.staticDeliveryAllocationItemRepository = staticDeliveryAllocationItemRepository;
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.organizationTransformer = organizationTransformer;
    }

    public List<WorkSchemaNode> apply(KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup) {
        levelMap = new HashMap<>();
        workTaskTypeNameMap = new HashMap<>();
        workTaskTypeMap = new HashMap<>();
        workSchemaNodeMap = new HashMap<>();
        knowledgeLevelSeries = knowledgeLevelSeriesService.getOrCreateEntity(knowledgeLevelSeriesGroup.getKnowledgeLevelSeries());
        Long knowledgeLevelSeriesId = knowledgeLevelSeries.getId();
        List<WorkSchemaNode> workSchemaNodeList = new ArrayList<>();
        CycleDto cycleDto = null;
        for (KnowledgeLevelGroup child : knowledgeLevelSeriesGroup.getChildren()) {
            if (cycleDto == null || !cycleDto.equals(child.getCycle())) {
                cycleDto = child.getCycle();
                List<CycleSubspanWithJoinsListDto> cycleSubspanWithJoinsListDtos = Optional.ofNullable(child.getCycle()).map(CycleDto::getId).map(cycleSubspanService::getCycleSubspansWithJoinsListDtos).orElseGet(ArrayList::new);
                Map<Integer, List<CycleSubspanWithJoinsListDto>> firstMap = cycleSubspanWithJoinsListDtos.stream().collect(Collectors.groupingBy(CycleSubspanWithJoinsListDto::zeroIndexedCycleDay));
                zicdToTimeToCycleSubspanMapMap = firstMap
                        .entrySet().stream().collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> entry.getValue().stream().filter(cs -> cs.timeSpan() != null).collect(Collectors.toMap(
                                        cs -> cs.timeSpan().getStartTimeDivisionInstant(),
                                        Function.identity()
                                ))
                        ));
            }
            KnowledgeLevel knowledgeLevel = getOrCreateT(() -> fixKnowledgeLevelSeriesId(child, knowledgeLevelSeriesId), levelMap, knowledgeLevelService::getOrCreateEntity);
            Function<WorkTaskTypeNameDto, WorkTaskTypeName> utNameFunction = (WorkTaskTypeNameDto dto)  -> workTaskTypeNameRepository.findByName(dto.name()).orElseGet(() -> workTaskTypeNameRepository.saveAndFlush(new WorkTaskTypeName(dto.name())));
            WorkTaskTypeName workTaskTypeName = getOrCreateT(child::getWorkTaskTypeName, workTaskTypeNameMap, utNameFunction);
            Set<WorkSchemaNode> workSchemaNodesSet = new HashSet<>();
            for (Bundle bundle : child.getChildren()) {
                List<WorkSchemaNode> workSchemaNodes = resolve(bundle, knowledgeLevel, workTaskTypeName);
                workSchemaNodeList.addAll(workSchemaNodes);
                workSchemaNodesSet.addAll(workSchemaNodes);
            }
            List<WorkSchemaNode> deletedRootNodes = knowledgeLevel.getWorkSchemaNodes()
                    .stream()
                    .filter(WorkSchemaNode::isUniqueRoot)
                    .filter(wsn -> !workSchemaNodesSet.contains(wsn))
                    .toList();
            deletedRootNodes.forEach(this::clearPreviousChildren);
            deleteNodes(deletedRootNodes);

        }


        return workSchemaNodeList;
    }

    @Transactional
    public boolean postKnowledgeLevelSeriesGroup(KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup) {
        List<WorkSchemaNode> nodes = this.apply(knowledgeLevelSeriesGroup);
        organizationTransformer.accept(nodes, knowledgeLevelSeriesGroup);
        return true;
    }

    private KnowledgeLevelDto fixKnowledgeLevelSeriesId(KnowledgeLevelGroup child, Long knowledgeLevelSeriesId) {
        KnowledgeLevelDto knowledgeLevel = child.getKnowledgeLevel();
        return new KnowledgeLevelDto(
                knowledgeLevel.getId(),
                knowledgeLevel.getName(),
                knowledgeLevel.getLevelOrdinal(),
                knowledgeLevelSeriesId
        );

    }

    private List<WorkSchemaNode> resolve(Bundle bundle, KnowledgeLevel knowledgeLevel, WorkTaskTypeName workTaskTypeName) {
        String bundleName = bundle.getName() != null ? bundle.getName() : bundle.getType() + bundle.getPath();
        Function<KnowledgeDomainDto, WorkTaskTypeDto> workTaskTypeDtoFunction = (knowledgeDomainDto) -> new WorkTaskTypeDto(
                null,
                workTaskTypeName.getName(),
                knowledgeDomainDto,
                knowledgeLevel.convertToDto(),
                null);
        WorkSchemaNode bundleWorkSchemaNode = getOrCreateTWithCustomKey(() -> WorkSchemaNodeDto.buildWithName(bundleName), workSchemaNodeMap, workSchemaNodeService::getOrCreateEntity, bundleName);
        clearPreviousChildren(bundleWorkSchemaNode);
        bundleWorkSchemaNode.setKnowledgeLevel(knowledgeLevel);
        for (DeliveryAllocationBase bundleChild : bundle.getChildren()) {
            if (bundleChild instanceof Bundle innerBundle) {
                List<WorkSchemaNode> resolve = resolve(innerBundle, knowledgeLevel, workTaskTypeName);
                for (WorkSchemaNode workSchemaNode : resolve) {
                    workSchemaNode.getClosureManager().attachToParent(bundleWorkSchemaNode);
                }
            } else if (bundleChild instanceof KnowledgeDomainGroup knowledgeDomainGroup) {
                List<WorkTaskType> list = knowledgeDomainGroup.getKnowledgeDomains().stream()
                        .map(knowledgeDomainDto -> getOrCreateTWithCustomKey(
                                () -> workTaskTypeDtoFunction.apply(knowledgeDomainDto),
                                workTaskTypeMap,
                                workTaskTypeService::getOrCreateEntity,
                                String.format("%s:%s", knowledgeDomainDto.getName(), knowledgeLevel.getLevelOrdinal())
                        ))
                        .toList();
                Map<Integer, DeliveryAllocationDto> integerDeliveryAllocationDtoMap = knowledgeDomainGroup.getChildren()
                        .stream()
                        .map(DeliveryAllocationList::toDeliveryAllocationDto)
                        .collect(Collectors.toMap(
                                DeliveryAllocationDto::deliveryAllocationSize,
                                Function.identity()
                        ));
                if (integerDeliveryAllocationDtoMap.isEmpty()) continue;
                List<DeliveryAllocationLeaf> leavesWithStartTimes = knowledgeDomainGroup.getChildren().stream()
                        .flatMap(DeliveryAllocationList::stream)
                        .filter(DeliveryAllocationLeaf::hasStartTime)
                        .toList();
                List<WorkSchemaNode> workSchemaNodeList = new ArrayList<>();
                for (WorkTaskType workTaskType : list) {
                    UUID wpssId = UUID.randomUUID();
                    AtomicInteger atomicInteger = new AtomicInteger();
                    Map<Integer, DeliveryAllocationDto> localMap = MappingFunctions.replaceValuesKeepKeys(
                            integerDeliveryAllocationDtoMap,
                            deliveryAllocationDto -> new DeliveryAllocationDto(
                                    TRANSIENT_ID_OFFSET + atomicInteger.incrementAndGet(),
                                    deliveryAllocationDto.deliveryAllocationSize(),
                                    deliveryAllocationDto.count(),
                                    wpssId,
                                    null
                            )
                    );
                    WorkProjectSeriesSchema workProjectSeriesSchema = workProjectSeriesSchemaService.getOrCreateEntity(new WorkProjectSeriesSchemaDto(
                            wpssId,
                            null,
                            localMap,
                            1,
                            30,
                            workTaskType.convertToDto()
                    ));
                    workProjectSeriesSchema.constructSchemaName();
                    addStaticAllocations(leavesWithStartTimes, workProjectSeriesSchema);
                    WorkSchemaNode workSchemaNode = workSchemaNodeRepository.save(new WorkSchemaNode(workProjectSeriesSchema));
                    workSchemaNodeList.add(workSchemaNode);
                }
                if (workSchemaNodeList.size() > 1) {
                    WorkSchemaNode carouselNode = workSchemaNodeRepository.save(new WorkSchemaNode(knowledgeDomainGroup.getKnowledgeDomains().stream().map(KnowledgeDomainDto::getName).collect(Collectors.joining(","))));
                    carouselNode.setAllowBundle(false);
                    workSchemaNodeList.forEach(wsn -> wsn.getClosureManager().attachToParent(carouselNode));
                    carouselNode.getClosureManager().attachToParent(bundleWorkSchemaNode);
                } else {
                    workSchemaNodeList.forEach(wsn -> wsn.getClosureManager().attachToParent(bundleWorkSchemaNode));
                }

            }
        }
        return List.of(bundleWorkSchemaNode);
    }

    private void clearPreviousChildren(WorkSchemaNode bundleWorkSchemaNode) {
        if (bundleWorkSchemaNode.getClosuresAsParent().size() > 1) {
            List<WorkSchemaNode> list = bundleWorkSchemaNode.getClosuresAsParent()
                    .stream().filter(c -> c.getDepth() > 0)
                    .map(Closure::getChild)
                    .toList();
            deleteNodes(list);
        }
    }

    private void deleteNodes(List<WorkSchemaNode> list) {
        List<Long> nodeIdList = list.stream().map(WorkSchemaNode::getId).toList();
        List<Long> closureIdList = list.stream().map(WorkSchemaNode::getClosureManager).map(ClosureManager::getAllClosures).flatMap(Collection::stream)
                .map(WorkSchemaClosure::getId)
                .distinct()
                .toList();
        GraphDtoPutRequestBody<WorkSchemaNodeDto> requestBody = new GraphDtoPutRequestBody<>(
                new GraphDto<>(new ArrayList<>(), new ArrayList<>()),
                nodeIdList,
                closureIdList
        );
        workSchemaNodeGraphService.putGraphDto(requestBody);
    }

    private void addStaticAllocations(List<DeliveryAllocationLeaf> leavesWithStartTimes, WorkProjectSeriesSchema workProjectSeriesSchema) {
        List<UUID> cycleSubspanGroupIdList = new ArrayList<>();
        for (DeliveryAllocationLeaf leafWithStartTime : leavesWithStartTimes) {
            Optional<StartTime> startTime = Optional.ofNullable(leafWithStartTime.getStartTime());
            startTime
                    .map(StartTime::zeroIndexedCycleDay)
                    .map(zicdToTimeToCycleSubspanMapMap::get)
                    .map(innerMap -> innerMap.get(startTime.get().time()))
                    .map(cycleSubspanWithJoinsListDto -> cycleSubspanWithJoinsListDto.cycleSubspanJoins().get(leafWithStartTime.getSize()))
                    .map(CycleSubspanJoinNestedDto::cycleSubspanGroupId)
                    .ifPresent(cycleSubspanGroupIdList::add);
        }
        List<StaticDeliveryAllocationItem> staticDeliveryAllocationItems = cycleSubspanGroupService.getEntitiesByIdList(cycleSubspanGroupIdList)
                .stream().map(workProjectSeriesSchema::addStaticDeliveryAllocationItem)
                .toList();
        staticDeliveryAllocationItemRepository.saveAllAndFlush(staticDeliveryAllocationItems);
    }


    private static <T, U extends Identifiable<?>> T getOrCreateT(Supplier<U> uSupplier, Map<String, T> cacheMap, Function<U,T> utFunction) {
        U u = uSupplier.get();
        return cacheMap.computeIfAbsent(u.getId().toString(), k -> utFunction.apply(u));
    }
    private static <T, U extends Identifiable<?>> T getOrCreateTWithCustomKey(Supplier<U> uSupplier, Map<String, T> cacheMap, Function<U,T> utFunction, String customKey) {
        U u = uSupplier.get();
        return cacheMap.computeIfAbsent(customKey, k -> utFunction.apply(u));
    }


}
