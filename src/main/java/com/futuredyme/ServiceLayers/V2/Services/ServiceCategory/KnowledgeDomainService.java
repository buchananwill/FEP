package com.futuredyme.ServiceLayers.V2.Services.ServiceCategory;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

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
    protected Function<KnowledgeDomainDto, KnowledgeDomain> getEntityCreateAndSaveFunction() {
        return (knowledgeDomainDto -> knowledgeDomainRepository.save(getEntityCreationFunction().apply(knowledgeDomainDto)));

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

    @NotNull
    private ServiceCategory getServiceCategoryReference(Long serviceCategoryId) {
        return serviceCategoryService.getRepository().getReferenceById(serviceCategoryId);
    }

    @Override
    protected PatchFromDto<KnowledgeDomain, KnowledgeDomainDto> getPuttingFunction() {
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
