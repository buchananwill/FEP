package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Dto.mapping.WorkProjectSeriesSchemaSummaryMapper;
import com.futuredyme.Dto.mapping.WorkSchemaNodeManualDefinitionMapper;
import com.futuredyme.Dto.mapping.WorkTaskTypeMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryRepository;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.FieldMapper;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.SelectiveCloner;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import com.futuredyme.ServiceLayers.V3.BaseDtoService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class WorkProjectSeriesSchemaService extends AbstractBaseService<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto,
        Long
        > implements BaseDtoService<WorkProjectSeriesSchemaDto> {

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final WorkTaskTypeService workTaskTypeService;
    private final DeliveryAllocationService deliveryAllocationService;
    private final WorkSchemaNodeManualDefinitionMapper workSchemaNodeManualDefinitionMapper;
    private final WorkProjectSeriesSchemaSummaryRepository workProjectSeriesSchemaSummaryRepository;
    private final WorkProjectSeriesSchemaSummaryMapper workProjectSeriesSchemaSummaryMapper;
    private final WorkTaskTypeMapper workTaskTypeMapper;


    public WorkProjectSeriesSchemaService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, DeliveryAllocationRepository deliveryAllocationRepository, WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeService workTaskTypeService, DeliveryAllocationService deliveryAllocationService,
                                          WorkSchemaNodeManualDefinitionMapper workSchemaNodeManualDefinitionMapper,
                                          WorkProjectSeriesSchemaSummaryRepository workProjectSeriesSchemaSummaryRepository,
                                          WorkProjectSeriesSchemaSummaryMapper workProjectSeriesSchemaSummaryMapper, WorkTaskTypeMapper workTaskTypeMapper) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workTaskTypeService = workTaskTypeService;
        this.deliveryAllocationService = deliveryAllocationService;
        this.workSchemaNodeManualDefinitionMapper = workSchemaNodeManualDefinitionMapper;
        this.workProjectSeriesSchemaSummaryRepository = workProjectSeriesSchemaSummaryRepository;
        this.workProjectSeriesSchemaSummaryMapper = workProjectSeriesSchemaSummaryMapper;
        this.workTaskTypeMapper = workTaskTypeMapper;
    }

    private WorkProjectSeriesSchema createWithoutItems(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto) {

        WorkTaskType workTaskType = workTaskTypeService.getOrCreateEntity(workProjectSeriesSchemaDto.workTaskType());


                return new WorkProjectSeriesSchema(
                        workProjectSeriesSchemaDto.name(),
                        workTaskType,
                        workProjectSeriesSchemaDto.userToProviderRatio()
                        );


    }

    @Override
    public WorkProjectSeriesSchema getOrCreateEntity(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto) {
        WorkTaskType workTaskType = workTaskTypeService.getOrCreateEntity(workProjectSeriesSchemaDto.workTaskType());
        WorkProjectSeriesSchema entity = null;
        if (workProjectSeriesSchemaDto.id() != null) {
            Optional<WorkProjectSeriesSchema> workProjectSeriesSchema = workProjectSeriesSchemaRepository.findById(workProjectSeriesSchemaDto.id());
            if (workProjectSeriesSchema.isPresent() && workProjectSeriesSchema.get().getWorkTaskType().equals(workTaskType)) {
                entity = workProjectSeriesSchema.get();
            }
        }
        if (entity == null) {
            WorkProjectSeriesSchemaDto.Builder builder = new WorkProjectSeriesSchemaDto.Builder();
            FieldMapper<WorkProjectSeriesSchemaDto, WorkTaskTypeDto, WorkProjectSeriesSchemaDto.Builder> fieldMapper = new FieldMapper<>(WorkProjectSeriesSchemaDto::workTaskType, builder::withWorkTaskType);
            SelectiveCloner<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchemaDto.Builder> selectiveCloner = new SelectiveCloner<>(
                    workProjectSeriesSchemaDto,
                    List.of(fieldMapper),
                    WorkProjectSeriesSchemaDto.Builder::build
            );
            Optional<WorkProjectSeriesSchema> workProjectSeriesSchema = getEntitiesFromDtoExampleList(List.of(selectiveCloner.produceSelectiveClone())).stream()
                    .filter(WorkProjectSeriesSchema.getDeliveryAllocationSizeAndCountPredicate(workProjectSeriesSchemaDto))
                    .findFirst();
            

            Supplier<WorkProjectSeriesSchema> schemaSupplier = () -> getEntityCreateAndSaveFunction().apply(new WorkProjectSeriesSchemaDto(
                     workProjectSeriesSchemaDto.id(),
                     workProjectSeriesSchemaDto.name(),
                     workProjectSeriesSchemaDto.deliveryAllocations(),
                    workProjectSeriesSchemaDto.userToProviderRatio(),
                     workTaskType.convertToDto()
             ));
            entity = workProjectSeriesSchema.orElseGet(schemaSupplier);
        }
        return entity;
    }

    @Override
    protected Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getEntityCreationFunction() {
        return this::createWithoutItems;
    }

    @Override
    protected Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getEntityCreateAndSaveFunction() {
        Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> baseFunction = super.getEntityCreateAndSaveFunction();
        return workProjectSeriesSchemaDto -> {
            WorkProjectSeriesSchema workProjectSeriesSchema = baseFunction.apply(workProjectSeriesSchemaDto);
            for (DeliveryAllocationDto deliveryAllocationDto : workProjectSeriesSchemaDto.deliveryAllocations().values()) {
                workProjectSeriesSchema.addDeliveryAllocation(deliveryAllocationDto);
            }
            return workProjectSeriesSchema;
        };
    }

    @Override
    protected PatchFromDto<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto> getPatchingFunction() {
        return ((workProjectSeriesSchema, workProjectSeriesSchemaDto) -> {
            workProjectSeriesSchema.setName(workProjectSeriesSchemaDto.name());
            workProjectSeriesSchema.setUserToProviderRatio(workProjectSeriesSchemaDto.userToProviderRatio());
            Map<Integer, DeliveryAllocationDto> integerDeliveryAllocationDtoMap = workProjectSeriesSchemaDto.deliveryAllocations();
            deliveryAllocationService.applyUpdate(workProjectSeriesSchema, integerDeliveryAllocationDtoMap);

            return workProjectSeriesSchema;
        });
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, Long> getRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectSeriesSchema> getSpecificationExecutor() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected Specification<WorkProjectSeriesSchema> createSpecFromDto(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto) {
        List<WorkTaskType> entitiesFromDtoExampleList = workTaskTypeService.getEntitiesFromDtoExampleList(List.of(workProjectSeriesSchemaDto.workTaskType()));
        if (entitiesFromDtoExampleList.isEmpty()) {
            return SpecificationUtils.matchNothing();
        } else {
                return entitiesFromDtoExampleList.stream()
                .map(wtt -> SpecificationUtils.<WorkProjectSeriesSchema, WorkTaskType>createSpecification(root -> root.get("workTaskType"), wtt))
                .reduce(Specification::or)
                .orElse(SpecificationUtils.matchNothing());
        }
    }

    public List<WorkProjectSeriesSchema> findAllWithGraph() {
        return workProjectSeriesSchemaRepository.findAll();
    }

    public List<WorkProjectSeriesSchemaDto> getWorkProjectSeriesSchemasByWorkTaskTypeIdList(List<Long> workTaskTypeIdList) {
        Specification<WorkProjectSeriesSchema> specificationInWorkTaskTypeIdList = SpecificationUtils.createSpecificationIn(root -> root.get("workTaskType").get("id"), workTaskTypeIdList);
        return getSpecificationExecutor().findAll(specificationInWorkTaskTypeIdList).stream().map(WorkProjectSeriesSchema::convertToDto).toList();
    }

    @Transactional
    public void assignSchemasToNodes(List<WorkSchemaNodeManualDefinitionDto> manualDefinitionDtoList, Map<String, WorkSchemaNode> nameToSavedNodeMap) {
        List<WorkSchemaNodeManualDefinitionDto> dtosWithSchemaDefinitions = manualDefinitionDtoList.stream()
                .filter(dto ->
                        Stream.of(dto.knowledgeDomainName(), dto.knowledgeLevelName(), dto.taskTypeName(), dto.allocationList())
                                .noneMatch(Objects::isNull)
                ).toList();

        Map<WorkSchemaNodeManualDefinitionDto, WorkProjectSeriesSchemaSummaryId> dtoToSummaryIdMap = dtosWithSchemaDefinitions
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        workSchemaNodeManualDefinitionMapper::dtoToWorkProjectSeriesSchemaSummaryId
                ));

        Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> summaryIdToWpssMap = getSummaryIdToWpssMap(dtoToSummaryIdMap.values());

        Set<WorkSchemaNodeManualDefinitionDto> notDone = new HashSet<>();


        // Assign the wpss that already existed:
        dtoToSummaryIdMap.forEach((key, value) -> Optional.ofNullable(summaryIdToWpssMap.get(value))
                .ifPresentOrElse(
                        workProjectSeriesSchema -> nameToSavedNodeMap.get(key.name()).setWorkProjectSeriesSchema(workProjectSeriesSchema),
                        () -> notDone.add(key)
                ));
        Set<WorkProjectSeriesSchemaSummaryId> collect = notDone.stream().map(dtoToSummaryIdMap::get).collect(Collectors.toSet());

        // Make new schemas and assign those too.
        Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> newWorkProjectSeriesSchemas = createFromSummaryIdCollection(collect);
        notDone.forEach(dto -> {
            WorkProjectSeriesSchema workProjectSeriesSchema = newWorkProjectSeriesSchemas.get(dtoToSummaryIdMap.get(dto));
            nameToSavedNodeMap.get(dto.name()).setWorkProjectSeriesSchema(workProjectSeriesSchema);
        });
    }

    public @NotNull Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> getSummaryIdToWpssMap(Collection<WorkProjectSeriesSchemaSummaryId> workProjectSeriesSchemaSummaryIds) {
        List<WorkProjectSeriesSchemaSummary> summariesThatExist = workProjectSeriesSchemaSummaryRepository.findAllById(workProjectSeriesSchemaSummaryIds);
        Map<WorkProjectSeriesSchemaSummaryId, Long> summaryIdToRealIdMap = summariesThatExist.stream().collect(Collectors.toMap(
                WorkProjectSeriesSchemaSummary::getId,
                WorkProjectSeriesSchemaSummary::getWorkProjectSeriesSchemaId
        ));
        Map<Long, WorkProjectSeriesSchema> idToWpssMap = MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaRepository.findAllById(summaryIdToRealIdMap.values()));
        return MappingFunctions.joinMapsOnValueGoesToKey(summaryIdToRealIdMap, idToWpssMap);
    }

    @Transactional
    public Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> createFromSummaryIdCollection(Set<WorkProjectSeriesSchemaSummaryId> schemaSummaryIds) {

        Set<WorkTaskTypeViewId> collect = schemaSummaryIds.stream()
                .map(WorkProjectSeriesSchemaSummary::new)
                .map(workTaskTypeMapper::toWorkTaskTypeViewId)
                .collect(Collectors.toSet());
        Map<WorkTaskTypeViewId, WorkTaskType> viewIdToTaskType = workTaskTypeService.getOrCreateFromViewId(collect);
        Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> responseMap = schemaSummaryIds.stream().collect(Collectors.toMap(

                        Function.identity(),
                        id -> {
                            WorkTaskType workTaskType = viewIdToTaskType.get(workTaskTypeMapper.toWorkTaskTypeViewId(new WorkProjectSeriesSchemaSummary(id)));
                            return new WorkProjectSeriesSchema(workTaskType).constructSchemaName();
                        }
                )
        );
        workProjectSeriesSchemaRepository.saveAllAndFlush(responseMap.values());

        responseMap.forEach((schemaSummaryId, newSchema) -> {
            newSchema.addDeliveryAllocations(schemaSummaryId.getAllocationList());
        });
        return responseMap;

    }
}
