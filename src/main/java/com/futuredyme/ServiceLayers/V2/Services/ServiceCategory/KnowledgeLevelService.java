package com.futuredyme.ServiceLayers.V2.Services.ServiceCategory;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class KnowledgeLevelService extends AbstractBaseService<KnowledgeLevel, KnowledgeLevelDto, Long> {
    
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    
    private final ServiceCategoryService serviceCategoryService;

    public KnowledgeLevelService(KnowledgeLevelRepository knowledgeLevelRepository, ServiceCategoryService serviceCategoryService) {
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.serviceCategoryService = serviceCategoryService;
    }

    @Override
    protected Function<KnowledgeLevelDto, KnowledgeLevel> getEntityCreationFunction() {
        return (knowledgeLevelDto -> {
            Long serviceCategoryId = knowledgeLevelDto.getServiceCategoryId();
            String name = knowledgeLevelDto.getName();
            Integer levelOrdinal = knowledgeLevelDto.getLevelOrdinal();
            ServiceCategory referenceById = getServiceCategoryReference(serviceCategoryId);
            return new KnowledgeLevel(name, levelOrdinal, referenceById);

        });
    }

    @NotNull
    private ServiceCategory getServiceCategoryReference(Long serviceCategoryId) {
        return serviceCategoryService.getRepository().getReferenceById(serviceCategoryId);
    }

    @Override
    protected PatchFromDto<KnowledgeLevel, KnowledgeLevelDto> getPatchingFunction() {
        return ((knowledgeLevel, knowledgeLevelDto) -> {
            String name = knowledgeLevelDto.getName();
            if (!knowledgeLevel.getName().equals(name))
                knowledgeLevel.setName(name);
            if (!knowledgeLevel.getLevelOrdinal().equals(knowledgeLevelDto.getLevelOrdinal()))
                knowledgeLevel.setLevelOrdinal(knowledgeLevelDto.getLevelOrdinal());
            Long serviceCategoryId = knowledgeLevelDto.getServiceCategoryId();
            if (!knowledgeLevel.getServiceCategory().getId().equals(serviceCategoryId)) {
                ServiceCategory serviceCategoryReference = getServiceCategoryReference(serviceCategoryId);
                knowledgeLevel.setServiceCategory(serviceCategoryReference);
            }
            return knowledgeLevel;
        });
    }

    @Override
    protected JpaRepository<KnowledgeLevel, Long> getRepository() {
        return knowledgeLevelRepository;
    }

    @Override
    protected JpaSpecificationExecutor<KnowledgeLevel> getSpecificationExecutor() {
        return knowledgeLevelRepository;
    }

    @Override
    protected Specification<KnowledgeLevel> createSpecFromDto(KnowledgeLevelDto knowledgeLevelDto) {
        Long serviceCategoryId = knowledgeLevelDto.getServiceCategoryId();
        Integer levelOrdinal = knowledgeLevelDto.getLevelOrdinal();
        Specification<KnowledgeLevel> specification = SpecificationUtils.createSpecification(root -> root.get("levelOrdinal"), levelOrdinal);
        Specification<KnowledgeLevel> and = SpecificationUtils.createSpecification(root -> root.get("serviceCategory").get("id"), serviceCategoryId);
        return specification.and(and);
    }
}
