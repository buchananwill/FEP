package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.*;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.*;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

@Component
public class WorkSchemaNodeTransformer {
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;
    private final KnowledgeLevelService knowledgeLevelService;
    private final WorkTaskTypeService workTaskTypeService;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;
    private final WorkSchemaNodeService workSchemaNodeService;
    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;
    private Map<String, WorkTaskType> workTaskTypeMap;
    private KnowledgeLevelSeries knowledgeLevelSeries;
    private Map<String, WorkSchemaNode> workSchemaNodeMap;
    private Map<String, WorkTaskTypeName> workTaskTypeNameMap;
    private Map<String, KnowledgeLevel> levelMap;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;

    public WorkSchemaNodeTransformer(KnowledgeLevelSeriesService knowledgeLevelSeriesService, KnowledgeLevelService knowledgeLevelService, WorkTaskTypeService workTaskTypeService, WorkTaskTypeNameRepository workTaskTypeNameRepository, WorkSchemaNodeService workSchemaNodeService, WorkProjectSeriesSchemaService workProjectSeriesSchemaService,
                                     WorkSchemaNodeRepository workSchemaNodeRepository) {
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
    }

    public List<WorkSchemaNode> apply(KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup) {
        levelMap = new HashMap<>();
        workTaskTypeNameMap = new HashMap<>();
        workTaskTypeMap = new HashMap<>();
        workSchemaNodeMap = new HashMap<>();
        knowledgeLevelSeries = knowledgeLevelSeriesService.getOrCreateEntity(knowledgeLevelSeriesGroup.getKnowledgeLevelSeries());
        List<WorkSchemaNode> workSchemaNodeList = new ArrayList<>();
        for (KnowledgeLevelGroup child : knowledgeLevelSeriesGroup.getChildren()) {
            KnowledgeLevel knowledgeLevel = getOrCreateT(child::getKnowledgeLevel, levelMap, knowledgeLevelService::getOrCreateEntity);
            Function<WorkTaskTypeNameDto, WorkTaskTypeName> utNameFunction = (WorkTaskTypeNameDto dto)  -> workTaskTypeNameRepository.findByName(dto.name()).orElseGet(() -> workTaskTypeNameRepository.saveAndFlush(new WorkTaskTypeName(dto.name())));
            WorkTaskTypeName workTaskTypeName = getOrCreateT(child::getWorkTaskTypeName, workTaskTypeNameMap, utNameFunction);
            for (Bundle bundle : child.getChildren()) {
                List<WorkSchemaNode> workSchemaNodes = resolve(bundle, knowledgeLevel, workTaskTypeName);
                workSchemaNodeList.addAll(workSchemaNodes);
            }

        }


        return workSchemaNodeList;
    }

    private List<WorkSchemaNode> resolve(Bundle bundle, KnowledgeLevel knowledgeLevel, WorkTaskTypeName workTaskTypeName) {
        String bundleName = bundle.getType() + bundle.getId();
        Function<KnowledgeDomainDto, WorkTaskTypeDto> workTaskTypeDtoFunction = (knowledgeDomainDto) -> new WorkTaskTypeDto(
                null,
                workTaskTypeName.getName(),
                knowledgeLevel.getKnowledgeLevelSeries().getId(),
                knowledgeDomainDto,
                knowledgeLevel.convertToDto(),
                null);
        WorkSchemaNode bundleWorkSchemaNode = getOrCreateTWithCustomKey(() -> WorkSchemaNodeDto.buildWithNameAndId(bundleName), workSchemaNodeMap, workSchemaNodeService::getOrCreateEntity, bundleName);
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
                            workTaskType.getId(),
                            localMap,
                            1,
                            30
                    ));
                    workProjectSeriesSchema.constructSchemaName();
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




    private static <T, U extends Identifiable<?>> T getOrCreateT(Supplier<U> uSupplier, Map<String, T> cacheMap, Function<U,T> utFunction) {
        U u = uSupplier.get();
        return cacheMap.computeIfAbsent(u.getId().toString(), k -> utFunction.apply(u));
    }
    private static <T, U extends Identifiable<?>> T getOrCreateTWithCustomKey(Supplier<U> uSupplier, Map<String, T> cacheMap, Function<U,T> utFunction, String customKey) {
        U u = uSupplier.get();
        return cacheMap.computeIfAbsent(customKey, k -> utFunction.apply(u));
    }


}
