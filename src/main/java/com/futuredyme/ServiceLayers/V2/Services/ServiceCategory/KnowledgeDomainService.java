package com.futuredyme.ServiceLayers.V2.Services.ServiceCategory;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Service
public class KnowledgeDomainService extends AbstractBaseService<KnowledgeDomain, KnowledgeDomainDto, Long> {

    private final KnowledgeDomainRepository knowledgeDomainRepository;

    private final ServiceCategoryService serviceCategoryService;

    public KnowledgeDomainService(KnowledgeDomainRepository knowledgeDomainRepository, ServiceCategoryService serviceCategoryService) {
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.serviceCategoryService = serviceCategoryService;
    }


    @Override
    protected Function<KnowledgeDomainDto, KnowledgeDomain> getEntityCreationFunction() {
        return (knowledgeDomainDto -> {
            Long serviceCategoryId = knowledgeDomainDto.getServiceCategoryId();
            String name = knowledgeDomainDto.getName();
            ServiceCategory referenceById = getServiceCategoryReference(serviceCategoryId);
            return new KnowledgeDomain(name, referenceById);

        });
    }

    @Override
    protected Specification<KnowledgeDomain> createSpecFromDto(KnowledgeDomainDto knowledgeDomainDto) {
        Long serviceCategoryId = knowledgeDomainDto.getServiceCategoryId();
        String domainDtoName = knowledgeDomainDto.getName();
        Specification<KnowledgeDomain> specName = SpecificationUtils.createSpecification(root -> root.get("name"), domainDtoName);
        Specification<KnowledgeDomain> specServiceCategory = SpecificationUtils.createSpecification(root -> root.get("serviceCategory").get("id"), serviceCategoryId);
        return specName.and(specServiceCategory);
    }

    @Override
    @Transactional
    public KnowledgeDomain getOrCreateEntity(KnowledgeDomainDto knowledgeDomainDto) {
        Long id = knowledgeDomainDto.getId();
        if (id != null) {
            Optional<KnowledgeDomain> byId = getRepository().findById(id);
            if (byId.isPresent()) return byId.get();
        }
        List<KnowledgeDomain> entitiesFromDtoExampleList = getEntitiesFromDtoExampleList(List.of(knowledgeDomainDto));
        if (!entitiesFromDtoExampleList.isEmpty()) return entitiesFromDtoExampleList.get(0);
        return getEntityCreateAndSaveFunction().apply(knowledgeDomainDto);
    }

    @NotNull
    private ServiceCategory getServiceCategoryReference(Long serviceCategoryId) {
        return serviceCategoryService.getRepository().getReferenceById(serviceCategoryId);
    }

    @Override
    protected PatchFromDto<KnowledgeDomain, KnowledgeDomainDto> getPatchingFunction() {
        return ((knowledgeDomain, knowledgeDomainDto) -> {
            String name = knowledgeDomainDto.getName();
            if (!knowledgeDomain.getName().equals(name))
                knowledgeDomain.setName(name);
            Long serviceCategoryId = knowledgeDomainDto.getServiceCategoryId();
            if (!knowledgeDomain.getServiceCategory().getId().equals(serviceCategoryId)) {
                ServiceCategory serviceCategoryReference = getServiceCategoryReference(serviceCategoryId);
                knowledgeDomain.setServiceCategory(serviceCategoryReference);
            }
            return knowledgeDomain;
        });
    }

    @Override
    protected JpaRepository<KnowledgeDomain, Long> getRepository() {
        return knowledgeDomainRepository;
    }

    @Override
    protected JpaSpecificationExecutor<KnowledgeDomain> getSpecificationExecutor() {
        return knowledgeDomainRepository;
    }
}
