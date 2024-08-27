package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Bespoke.IntersectionGeneratorMatrix;
import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.WorkTaskTypeMatrix;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.IntersectionGenerator;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.Specifications.WorkTaskTypeSpec;
import com.futuredyme.ServiceLayers.V2.Interfaces.NamedEntitySearch;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainGraphService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class WorkTaskTypeService extends AbstractTypeService<
        WorkTask,
        WorkTaskType,
        WorkTaskTypeDto
        > implements NamedEntitySearch<WorkTaskType, WorkTaskTypeDto, Long> {

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final KnowledgeDomainService knowledgeDomainService;
    private final KnowledgeLevelService knowledgeLevelService;

    private final ValidationTypeRepository validationTypeRepository;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;
    private final KnowledgeDomainGraphService knowledgeDomainGraphService;
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    public WorkTaskTypeService(WorkTaskTypeRepository workTaskTypeRepository, KnowledgeDomainService knowledgeDomainService, KnowledgeLevelService knowledgeLevelService, ValidationTypeRepository validationTypeRepository,
                               WorkTaskTypeNameRepository workTaskTypeNameRepository, KnowledgeDomainGraphService knowledgeDomainGraphService, KnowledgeLevelSeriesService knowledgeLevelSeriesService) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.validationTypeRepository = validationTypeRepository;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
        this.knowledgeDomainGraphService = knowledgeDomainGraphService;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
    }


    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreationFunction() {
        return (dto -> {
            String name = dto.getName();

            WorkTaskTypeName workTaskTypeName = findOrCreateName(name);
            KnowledgeDomain knowledgeDomain = Optional.ofNullable(dto.getKnowledgeDomain()).map(knowledgeDomainService::getOrCreateEntity).orElseThrow();
            KnowledgeLevel knowledgeLevel = Optional.ofNullable(dto.getKnowledgeLevel()).map(knowledgeLevelService::getOrCreateEntity).orElse(null);
            ValidationType validationType = Optional.ofNullable(dto.getDeliveryValidationTypeId()).flatMap(validationTypeRepository::findById).orElse(null);

            return new WorkTaskType(workTaskTypeName, knowledgeDomain, knowledgeLevel, validationType);
        });
    }



    protected @NotNull WorkTaskTypeName findOrCreateName(@NotNull String name) {
        return workTaskTypeNameRepository.findByName(name).orElseGet(() -> workTaskTypeNameRepository.save(new WorkTaskTypeName(name)));
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getRepository() {
        return workTaskTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkTaskType> getSpecificationExecutor() {
        return workTaskTypeRepository;
    }

    @Override
    protected Specification<WorkTaskType> createSpecFromDto(WorkTaskTypeDto workTaskTypeDto) {
        Specification<WorkTaskType> spec = Specification.where(null);
        return spec.and(WorkTaskTypeSpec.hasKnowledgeLevelSeriesId(workTaskTypeDto.getKnowledgeLevelSeriesId()))
                .and(WorkTaskTypeSpec.hasKnowledgeLevelOrdinal(workTaskTypeDto.getKnowledgeLevelLevelOrdinal()))
                .and(WorkTaskTypeSpec.hasKnowledgeDomainId(workTaskTypeDto.getKnowledgeDomainId()))
                .and(WorkTaskTypeSpec.hasKnowledgeDomainName(workTaskTypeDto.getKnowledgeDomainName()))
                .and(WorkTaskTypeSpec.hasValidationTypeId(workTaskTypeDto.getDeliveryValidationTypeId()))
                .and(WorkTaskTypeSpec.hasName(workTaskTypeDto.getName()));
    }

    @Override
    public List<WorkTaskType> getEntitiesByNameLike(String typeNameLike) {
        return workTaskTypeRepository.findByName_NameLike(typeNameLike);
    }

    @Override
    public List<WorkTaskTypeDto> getDtoListByNameLike(String typeNameLike) {
        return getEntitiesByNameLike(typeNameLike).stream().map(WorkTaskType::convertToDto).toList();
    }

    @Transactional
    public List<WorkTaskTypeDto> generateWorkTaskTypeDtoListFromMatrix(IntersectionGeneratorMatrix<KnowledgeDomainDto, KnowledgeLevelDto> intersectionGeneratorMatrix, Long validationTypeId) {
        ValidationType validationType = validationTypeRepository.findById(validationTypeId).orElseThrow();
        List<WorkTaskTypeDto> list = generateWorkTaskTypesFromMatrix(intersectionGeneratorMatrix, validationType).stream().map(WorkTaskType::convertToDto).toList();
        workTaskTypeRepository.flush();
        return list;
    }

    @Transactional
    public List<WorkTaskType> generateWorkTaskTypesFromMatrix(IntersectionGeneratorMatrix<KnowledgeDomainDto, KnowledgeLevelDto> generatorMatrix, ValidationType validationType) {
        Predicate<String> nameExists = workTaskTypeRepository::existsByName_Name;
        Predicate<WorkTaskType> workTaskTypeNameExists = (WorkTaskType wtt) -> nameExists.test(wtt.getName());
        List<List<Integer>> matrix = generatorMatrix.getGeneratorMatrix();
        List<KnowledgeLevelDto> columnReferenceList = generatorMatrix.getColumnReferenceList();
        List<KnowledgeDomainDto> rowReferenceList = generatorMatrix.getRowReferenceList();
        List<KnowledgeLevel> knowledgeLevelList = knowledgeLevelService.getEntitiesByDtosWithIdList(columnReferenceList);
        List<KnowledgeDomain> knowledgeDomainList = knowledgeDomainService.getEntitiesByDtosWithIdList(rowReferenceList);
        IntersectionGeneratorMatrix<KnowledgeDomain, KnowledgeLevel> knowledgeDomainKnowledgeLevelIntersectionGeneratorMatrix = new IntersectionGeneratorMatrix<>(knowledgeDomainList, knowledgeLevelList, matrix);
        IntersectionGenerator<KnowledgeDomain, KnowledgeLevel, WorkTaskType> intersectionGenerator = new IntersectionGenerator<>(
                (knowledgeDomain ->
                        (knowledgeLevel ->
                                (counter) -> {
                                    String name = String.format("%s: %s (%s)", knowledgeDomain.getName(), knowledgeLevel.getName(), counter);
                                    return new WorkTaskType(findOrCreateName(name), knowledgeDomain, knowledgeLevel, validationType);
                                }))
        );
        List<WorkTaskType> workTaskTypes = intersectionGenerator.generateFromMatrix(knowledgeDomainKnowledgeLevelIntersectionGeneratorMatrix);
        Map<Boolean, List<WorkTaskType>> collect = workTaskTypes.stream().collect(Collectors.groupingBy(workTaskTypeNameExists::test));
        List<WorkTaskType> responseTypes;
        if (collect.containsKey(false)) {
            responseTypes = workTaskTypeRepository.saveAll(collect.get(false));
        } else {
            responseTypes = new ArrayList<>();
        }
        if (collect.containsKey(true)) {

            List<String> nameList = collect.get(true).stream().map(WorkTaskType::getName).toList();
            Map<String, WorkTaskType> nameToExistingTaskMap = workTaskTypeRepository.findByName_NameIn(nameList).stream().collect(Collectors.toMap(
                    WorkTaskType::getName,
                    Function.identity()
            ));
            List<WorkTaskType> stillNeedSaving = new ArrayList<>();
            for (WorkTaskType workTaskType : collect.get(true)) {
                WorkTaskType workTaskTypePrior = nameToExistingTaskMap.get(workTaskType.getName());
                if (workTaskTypePrior.getValidationType().equals(workTaskType.getValidationType())) {
                    responseTypes.add(workTaskTypePrior);
                } else {
                    String duplicateName = workTaskType.getName();
                    addUuidSuffix(workTaskType, duplicateName);
                    while (workTaskTypeNameExists.test(workTaskType)) {
                        addUuidSuffix(workTaskType, duplicateName);
                    }
                    stillNeedSaving.add(workTaskType);
                }
            }
            List<WorkTaskType> workTaskTypesSavedWithSuffixedNames = workTaskTypeRepository.saveAll(stillNeedSaving);
            responseTypes.addAll(workTaskTypesSavedWithSuffixedNames);
        }
        return responseTypes;

    }

    private static void addUuidSuffix(WorkTaskType workTaskType, String duplicateName) {
        workTaskType.setName(duplicateName + UUID.randomUUID());
    }

    public List<WorkTaskTypeNameDto> getNames() {
        return workTaskTypeNameRepository.findAll().stream().map(WorkTaskTypeNameDto::extract).toList();
    }

    public List<WorkTaskType> getWorkTaskTypes(WorkTaskTypeMatrix workTaskTypeMatrix) {
        List<KnowledgeDomain> list = getKnowledgeDomainList(workTaskTypeMatrix);
        List<KnowledgeDomainDto> finalKDtoList = list.stream().map(KnowledgeDomain::convertToDto).toList();
        List<KnowledgeLevelDto> knowledgeLevelDtos = workTaskTypeMatrix.getKnowledgeLevelSeriesDtoSet()
                .stream().map(this::getKnowledgeLevels)
                .flatMap(List::stream)
                .map(KnowledgeLevel::convertToDto)
                .toList();
        List<WorkTaskTypeDto> crossProduct = finalKDtoList.stream()
                .flatMap(knowledgeDomainDto ->
                        knowledgeLevelDtos.stream().flatMap(knowledgeLevelDto ->
                                workTaskTypeMatrix.getWorkTaskTypeNames().stream().map(name ->
                                        new WorkTaskTypeDto(
                                                null,
                                                name,
                                                knowledgeDomainDto,
                                                knowledgeLevelDto,
                                                null
                                        )
                                )
                        )).toList();
        return getEntitiesFromDtoExampleList(crossProduct);
    }

    private @NotNull List<KnowledgeDomain> getKnowledgeDomainList(WorkTaskTypeMatrix workTaskTypeMatrix) {
        @NotNull List<KnowledgeDomain> dtosFromExampleList = knowledgeDomainService.getEntitiesFromDtoExampleList(new ArrayList<>(workTaskTypeMatrix.getKnowledgeDomainDtoInclusionSet()));
        List<KnowledgeDomainDto> excludedKnowledgeDomains = knowledgeDomainService.getDtosFromExampleList(new ArrayList<>(workTaskTypeMatrix.getKnowledgeDomainDtoExclusionSet()));
        HashSet<Long> excludedIdSet = new HashSet<>(MappingFunctions.getIds(excludedKnowledgeDomains));
        List<KnowledgeDomain> list = dtosFromExampleList.stream()
                .map(KnowledgeDomain::getClosuresAsParent)
                .flatMap(List::stream)
                .map(KnowledgeDomainClosure::getChild)
                .filter(kd -> !excludedIdSet.contains(kd.getId()))
                .toList();
        return list;
    }

    private List<KnowledgeLevel> getKnowledgeLevels(KnowledgeLevelSeriesDto knowledgeLevelSeriesDto) {
        if (knowledgeLevelSeriesDto.getKnowledgeLevels().isEmpty()) {
            KnowledgeLevelSeries entityById = knowledgeLevelSeriesService.getEntityById(knowledgeLevelSeriesDto.getId());
            if (entityById == null) {
                entityById = knowledgeLevelSeriesService.getEntitiesFromDtoExampleList(List.of(knowledgeLevelSeriesDto)).stream().findFirst().orElseThrow();
            }
            return new ArrayList<>(entityById.getKnowledgeLevels());
        } else {
            return knowledgeLevelService.getEntitiesFromDtoExampleList(knowledgeLevelSeriesDto.getKnowledgeLevels());
        }
    }
}
