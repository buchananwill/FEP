package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.NamedEntitySearch;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import com.futuredyme.ServiceLayers.V2.Services.NameSearchHandler;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.ServiceCategoryService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
@Service
public class WorkTaskTypeService extends AbstractTypeService<
        WorkTask,
        WorkTaskType,
        WorkTaskTypeDto
        > implements NamedEntitySearch<WorkTaskType, WorkTaskTypeDto, Long> {

    private final NameSearchHandler<WorkTaskType, WorkTaskTypeDto, Long> nameSearchHandler;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final KnowledgeDomainService knowledgeDomainService;
    private final KnowledgeLevelService knowledgeLevelService;

    private final ValidationTypeRepository validationTypeRepository;

    public WorkTaskTypeService(WorkTaskTypeRepository workTaskTypeRepository, KnowledgeDomainService knowledgeDomainService, KnowledgeLevelService knowledgeLevelService, ValidationTypeRepository validationTypeRepository) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.validationTypeRepository = validationTypeRepository;
        nameSearchHandler = new NameSearchHandler<>(workTaskTypeRepository);
    }

    @Override
    public WorkTaskType getOrCreateType(WorkTaskTypeDto dto) {
        Optional<WorkTaskType> byId = workTaskTypeRepository.findById(dto.getId());
        return byId.orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));
    }

    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreateAndSaveFunction() {
        return dto -> workTaskTypeRepository.save(
                getEntityCreationFunction().apply(dto)
        );
    }

    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreationFunction() {
        return (dto -> {
            Long deliveryValidationTypeId = dto.getDeliveryValidationTypeId();
            Long knowledgeDomainId = dto.getKnowledgeDomainId();
            Long knowledgeLevelId = dto.getKnowledgeLevelId();
            String name = dto.getName();

            KnowledgeDomain knowledgeDomain = knowledgeDomainService.getEntityById(knowledgeDomainId);
            KnowledgeLevel knowledgeLevel = knowledgeLevelService.getEntityById(knowledgeLevelId);
            ValidationType validationType = validationTypeRepository.findById(deliveryValidationTypeId).orElseThrow();

            return new WorkTaskType(name, knowledgeDomain, knowledgeLevel, validationType);
        });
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
    public List<WorkTaskType> getEntitiesByNameLike(String typeNameLike) {
        return nameSearchHandler.getEntitiesByNameLike(typeNameLike);
    }

    @Override
    public List<WorkTaskTypeDto> getDtoListByNameLike(String typeNameLike) {
        return nameSearchHandler.getDtoListByNameLike(typeNameLike);
    }
}
