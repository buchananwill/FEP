package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Bespoke.LessonAllocationInit;
import com.futuredyme.Dto.Bespoke.SchoolYearPlanInitDto;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.FieldMapper;
import com.futuredyme.ServiceLayers.Utils.SelectiveCloner;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import com.futuredyme.Utils.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
public class WorkProjectSeriesSchemaService extends AbstractBaseService<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto,
        Long
        > {

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final WorkTaskTypeService workTaskTypeService;
    private final DeliveryAllocationService deliveryAllocationService;


    public WorkProjectSeriesSchemaService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, DeliveryAllocationRepository deliveryAllocationRepository, WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeService workTaskTypeService, DeliveryAllocationService deliveryAllocationService) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.workTaskTypeService = workTaskTypeService;
        this.deliveryAllocationService = deliveryAllocationService;
    }





    private WorkProjectSeriesSchema createWithoutItems(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto) {

        WorkTaskType workTaskType = workTaskTypeService.getOrCreateEntity(workProjectSeriesSchemaDto.workTaskType());


                return new WorkProjectSeriesSchema(
                        workProjectSeriesSchemaDto.name(),
                        workTaskType,
                        workProjectSeriesSchemaDto.workProjectBandwidth(),
                        workProjectSeriesSchemaDto.userToProviderRatio()
                        );


    }


    protected BiConsumer<DeliveryAllocation, DeliveryAllocationDto> getMetaDataPatcher() {
        return ((deliveryAllocation, deliveryAllocationDto) -> {

        });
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
                     workProjectSeriesSchemaDto.workProjectBandwidth(),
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
            workProjectSeriesSchema.setWorkProjectBandwidth(workProjectSeriesSchemaDto.workProjectBandwidth());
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
        return workTaskTypeService.getEntitiesFromDtoExampleList(List.of(workProjectSeriesSchemaDto.workTaskType()))
                .stream()
                .map(wtt -> SpecificationUtils.<WorkProjectSeriesSchema, WorkTaskType>createSpecification(root -> root.get("workTaskType"), wtt))
                .reduce(Specification::or)
                .orElseThrow();
    }

    public List<WorkProjectSeriesSchema> findAllWithGraph() {
        return workProjectSeriesSchemaRepository.findAll();
    }

    public List<WorkProjectSeriesSchemaDto> getWorkProjectSeriesSchemasByWorkTaskTypeIdList(List<Long> workTaskTypeIdList) {
        Specification<WorkProjectSeriesSchema> specificationInWorkTaskTypeIdList = SpecificationUtils.createSpecificationIn(root -> root.get("workTaskType").get("id"), workTaskTypeIdList);
        return getSpecificationExecutor().findAll(specificationInWorkTaskTypeIdList).stream().map(WorkProjectSeriesSchema::convertToDto).toList();
    }



    @Transactional
    public List<WorkProjectSeriesSchemaDto> createFromSchoolYearPlans(SchoolYearPlanInitDto schoolYearPlanInitDto) {
        Map<Integer, Map<String, LessonAllocationInit>> schoolYearPlans = schoolYearPlanInitDto.getYearLessonAllocationPlans();
        List<WorkProjectSeriesSchema> allSavedSchemas = new ArrayList<>();
        for (Integer schoolYearInt : schoolYearPlans.keySet()) {
            List<WorkProjectSeriesSchema> newSchemas = new ArrayList<>();
            Map<String, LessonAllocationInit> stringLessonAllocationInitMap = schoolYearPlans.get(schoolYearInt);
            Specification<WorkTaskType> wttSpec = SpecificationUtils.createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), schoolYearInt);
            List<WorkTaskType> workTaskTypes = workTaskTypeRepository.findAll(wttSpec);
            for (WorkTaskType workTaskType : workTaskTypes) {
                LessonAllocationInit lessonAllocationInit = stringLessonAllocationInitMap.get(StringUtils.toPascalCase(workTaskType.getKnowledgeDomain().getName()));
                if (lessonAllocationInit == null) continue;
                WorkProjectSeriesSchema workProjectSeriesSchema = new WorkProjectSeriesSchema(workTaskType);
                int remainingForSinglePeriods = addDoubleAllocation(lessonAllocationInit, workProjectSeriesSchema);
                workProjectSeriesSchema.addDeliveryAllocation(new DeliveryAllocationDto(null, 1, remainingForSinglePeriods, workProjectSeriesSchema.getId()));
                workProjectSeriesSchema.constructSchemaName();
                newSchemas.add(workProjectSeriesSchema);
            }
            allSavedSchemas.addAll(workProjectSeriesSchemaRepository.saveAll(newSchemas));
        }
        workProjectSeriesSchemaRepository.flush();

        return allSavedSchemas.stream().map(WorkProjectSeriesSchema::convertToDto).toList();
    }

    private static int addDoubleAllocation(LessonAllocationInit lessonAllocationInit, WorkProjectSeriesSchema workProjectSeriesSchema) {
        int totalPeriods = lessonAllocationInit.totalPeriods();
        if (lessonAllocationInit.doubleLessons() > 0) {
            DeliveryAllocationDto deliveryAllocationDto = new DeliveryAllocationDto(null, 2, lessonAllocationInit.doubleLessons(), workProjectSeriesSchema.getId());
            DeliveryAllocation deliveryAllocation = workProjectSeriesSchema.addDeliveryAllocation(deliveryAllocationDto);
            totalPeriods = totalPeriods - deliveryAllocation.getAllocationArea().getArea();
            if (totalPeriods < 0) throw new IllegalArgumentException("Number of double lessons exceeds total number of periods!");
        }
        return totalPeriods;
    }
}
