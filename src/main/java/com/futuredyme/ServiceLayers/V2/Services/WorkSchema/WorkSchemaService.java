package com.futuredyme.ServiceLayers.V2.Services.WorkSchema;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Dto.mapping.WorkSchemaSummaryMapper;
import com.futuredyme.Dto.mapping.WorkSchemaNodeManualDefinitionMapper;
import com.futuredyme.Dto.mapping.WorkTypeMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummaryId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummaryRepository;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTypeViewId;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import com.futuredyme.ServiceLayers.Utils.FieldMapper;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.SelectiveCloner;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTypeService;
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
public class WorkSchemaService extends AbstractBaseService<
        WorkSchema,
        WorkSchemaDto
        > implements BaseDtoService<WorkSchemaDto> {

    private final WorkSchemaRepository workSchemaRepository;

    private final WorkTypeService workTypeService;
    private final DeliveryAllocationService deliveryAllocationService;
    private final WorkSchemaNodeManualDefinitionMapper workSchemaNodeManualDefinitionMapper;
    private final WorkSchemaSummaryRepository workSchemaSummaryRepository;
    private final WorkSchemaSummaryMapper workSchemaSummaryMapper;
    private final WorkTypeMapper workTypeMapper;


    public WorkSchemaService(WorkSchemaRepository workSchemaRepository, DeliveryAllocationRepository deliveryAllocationRepository, WorkTypeRepository workTypeRepository, WorkTypeService workTypeService, DeliveryAllocationService deliveryAllocationService,
                             WorkSchemaNodeManualDefinitionMapper workSchemaNodeManualDefinitionMapper,
                             WorkSchemaSummaryRepository workSchemaSummaryRepository,
                             WorkSchemaSummaryMapper workSchemaSummaryMapper, WorkTypeMapper workTypeMapper) {
        this.workSchemaRepository = workSchemaRepository;
        this.workTypeService = workTypeService;
        this.deliveryAllocationService = deliveryAllocationService;
        this.workSchemaNodeManualDefinitionMapper = workSchemaNodeManualDefinitionMapper;
        this.workSchemaSummaryRepository = workSchemaSummaryRepository;
        this.workSchemaSummaryMapper = workSchemaSummaryMapper;
        this.workTypeMapper = workTypeMapper;
    }

    private WorkSchema createWithoutItems(WorkSchemaDto workSchemaDto) {

        WorkType workType = workTypeService.getOrCreateEntity(workSchemaDto.workTypeDto());


                return new WorkSchema(
                        workSchemaDto.name(),
                        workType,
                        workSchemaDto.userToProviderRatio()
                        );


    }

    @Override
    public WorkSchema getOrCreateEntity(WorkSchemaDto workSchemaDto) {
        WorkType workType = workTypeService.getOrCreateEntity(workSchemaDto.workTypeDto());
        WorkSchema entity = null;
        if (workSchemaDto.id() != null) {
            Optional<WorkSchema> workSchema = workSchemaRepository.findById(workSchemaDto.id());
            if (workSchema.isPresent() && workSchema.get().getWorkType().equals(workType)) {
                entity = workSchema.get();
            }
        }
        if (entity == null) {
            WorkSchemaDto.Builder builder = new WorkSchemaDto.Builder();
            FieldMapper<WorkSchemaDto, WorkTypeDto, WorkSchemaDto.Builder> fieldMapper = new FieldMapper<>(WorkSchemaDto::workTypeDto, builder::withWorkType);
            SelectiveCloner<WorkSchemaDto, WorkSchemaDto.Builder> selectiveCloner = new SelectiveCloner<>(
                    workSchemaDto,
                    List.of(fieldMapper),
                    WorkSchemaDto.Builder::build
            );
            Optional<WorkSchema> workSchema = getEntitiesFromDtoExampleList(List.of(selectiveCloner.produceSelectiveClone())).stream()
                    .filter(WorkSchema.getDeliveryAllocationSizeAndCountPredicate(workSchemaDto))
                    .findFirst();
            

            Supplier<WorkSchema> schemaSupplier = () -> getEntityCreateAndSaveFunction().apply(new WorkSchemaDto(
                     workSchemaDto.id(),
                     workSchemaDto.name(),
                     workSchemaDto.deliveryAllocations(),
                    workSchemaDto.userToProviderRatio(),
                     workType.convertToDto()
             ));
            entity = workSchema.orElseGet(schemaSupplier);
        }
        return entity;
    }

    @Override
    protected Function<WorkSchemaDto, WorkSchema> getEntityCreationFunction() {
        return this::createWithoutItems;
    }

    @Override
    protected Function<WorkSchemaDto, WorkSchema> getEntityCreateAndSaveFunction() {
        Function<WorkSchemaDto, WorkSchema> baseFunction = super.getEntityCreateAndSaveFunction();
        return workSchemaDto -> {
            WorkSchema workSchema = baseFunction.apply(workSchemaDto);
            for (DeliveryAllocationDto deliveryAllocationDto : workSchemaDto.deliveryAllocations().values()) {
                workSchema.addDeliveryAllocation(deliveryAllocationDto);
            }
            return workSchema;
        };
    }

    @Override
    protected PatchFromDto<WorkSchema, WorkSchemaDto> getPatchingFunction() {
        return ((workSchema, workSchemaDto) -> {
            workSchema.setName(workSchemaDto.name());
            workSchema.setUserToProviderRatio(workSchemaDto.userToProviderRatio());
            Map<Integer, DeliveryAllocationDto> integerDeliveryAllocationDtoMap = workSchemaDto.deliveryAllocations();
            deliveryAllocationService.applyUpdate(workSchema, integerDeliveryAllocationDtoMap);

            return workSchema;
        });
    }

    @Override
    protected JpaRepository<WorkSchema, Long> getRepository() {
        return workSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSchema> getSpecificationExecutor() {
        return workSchemaRepository;
    }

    @Override
    protected Specification<WorkSchema> createSpecFromDto(WorkSchemaDto workSchemaDto) {
        List<WorkType> entitiesFromDtoExampleList = workTypeService.getEntitiesFromDtoExampleList(List.of(workSchemaDto.workTypeDto()));
        if (entitiesFromDtoExampleList.isEmpty()) {
            return SpecificationUtils.matchNothing();
        } else {
                return entitiesFromDtoExampleList.stream()
                .map(wtt -> SpecificationUtils.<WorkSchema, WorkType>createSpecification(root -> root.get("workType"), wtt))
                .reduce(Specification::or)
                .orElse(SpecificationUtils.matchNothing());
        }
    }

    public List<WorkSchema> findAllWithGraph() {
        return workSchemaRepository.findAll();
    }

    public List<WorkSchemaDto> getWorkSchemasByWorkTypeIdList(List<Long> workTypeIdList) {
        Specification<WorkSchema> specificationInWorkTypeIdList = SpecificationUtils.createSpecificationIn(root -> root.get("workType").get("id"), workTypeIdList);
        return getSpecificationExecutor().findAll(specificationInWorkTypeIdList).stream().map(WorkSchema::convertToDto).toList();
    }

    @Transactional
    public void assignSchemasToNodes(List<WorkSchemaNodeManualDefinitionDto> manualDefinitionDtoList, Map<String, WorkSchemaNode> nameToSavedNodeMap) {
        List<WorkSchemaNodeManualDefinitionDto> dtosWithSchemaDefinitions = manualDefinitionDtoList.stream()
                .filter(dto ->
                        Stream.of(dto.knowledgeDomainName(), dto.knowledgeLevelName(), dto.workTypeCategory(), dto.allocationList())
                                .noneMatch(Objects::isNull)
                ).toList();

        Map<WorkSchemaNodeManualDefinitionDto, WorkSchemaSummaryId> dtoToSummaryIdMap = dtosWithSchemaDefinitions
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        workSchemaNodeManualDefinitionMapper::dtoToWorkSchemaSummaryId
                ));

        Map<WorkSchemaSummaryId, WorkSchema> summaryIdToWpssMap = getSummaryIdToWpssMap(dtoToSummaryIdMap.values());

        Set<WorkSchemaNodeManualDefinitionDto> notDone = new HashSet<>();


        // Assign the wpss that already existed:
        dtoToSummaryIdMap.forEach((key, value) -> Optional.ofNullable(summaryIdToWpssMap.get(value))
                .ifPresentOrElse(
                        workSchema -> nameToSavedNodeMap.get(key.name()).setWorkSchema(workSchema),
                        () -> notDone.add(key)
                ));
        Set<WorkSchemaSummaryId> collect = notDone.stream().map(dtoToSummaryIdMap::get).collect(Collectors.toSet());

        // Make new schemas and assign those too.
        Map<WorkSchemaSummaryId, WorkSchema> newWorkSchemas = createFromSummaryIdCollection(collect);
        notDone.forEach(dto -> {
            WorkSchema workSchema = newWorkSchemas.get(dtoToSummaryIdMap.get(dto));
            nameToSavedNodeMap.get(dto.name()).setWorkSchema(workSchema);
        });
    }

    public @NotNull Map<WorkSchemaSummaryId, WorkSchema> getSummaryIdToWpssMap(Collection<WorkSchemaSummaryId> workSchemaSummaryIds) {
        List<WorkSchemaSummary> summariesThatExist = workSchemaSummaryRepository.findAllById(workSchemaSummaryIds);
        Map<WorkSchemaSummaryId, Long> summaryIdToRealIdMap = summariesThatExist.stream().collect(Collectors.toMap(
                WorkSchemaSummary::getId,
                WorkSchemaSummary::getWorkSchemaId
        ));
        Map<Long, WorkSchema> idToWpssMap = MappingFunctions.mapIdsToEntities(workSchemaRepository.findAllById(summaryIdToRealIdMap.values()));
        return MappingFunctions.joinMapsOnValueGoesToKey(summaryIdToRealIdMap, idToWpssMap);
    }

    @Transactional
    public Map<WorkSchemaSummaryId, WorkSchema> createFromSummaryIdCollection(Set<WorkSchemaSummaryId> schemaSummaryIds) {

        Set<WorkTypeViewId> collect = schemaSummaryIds.stream()
                .map(WorkSchemaSummary::new)
                .map(workTypeMapper::toWorkTypeViewId)
                .collect(Collectors.toSet());
        Map<WorkTypeViewId, WorkType> viewIdToTaskType = workTypeService.getOrCreateFromViewId(collect);
        Map<WorkSchemaSummaryId, WorkSchema> responseMap = schemaSummaryIds.stream().collect(Collectors.toMap(

                        Function.identity(),
                        id -> {
                            WorkType workType = viewIdToTaskType.get(workTypeMapper.toWorkTypeViewId(new WorkSchemaSummary(id)));
                            return new WorkSchema(workType).constructSchemaName();
                        }
                )
        );
        workSchemaRepository.saveAllAndFlush(responseMap.values());

        responseMap.forEach((schemaSummaryId, newSchema) -> {
            newSchema.addDeliveryAllocations(schemaSummaryId.getAllocationList());
        });
        return responseMap;

    }
}
