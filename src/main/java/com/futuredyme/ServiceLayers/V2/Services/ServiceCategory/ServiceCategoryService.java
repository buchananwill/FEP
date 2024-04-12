package com.futuredyme.ServiceLayers.V2.Services.ServiceCategory;

import com.futuredyme.Dto.Generic.Primary.ServiceCategoryDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.ServiceLayers.Repositories.ServiceCategoryRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class ServiceCategoryService extends AbstractBaseService<ServiceCategory, ServiceCategoryDto, Long> {

    private final ServiceCategoryRepository serviceCategoryRepository;

    public ServiceCategoryService(ServiceCategoryRepository serviceCategoryRepository) {
        this.serviceCategoryRepository = serviceCategoryRepository;
    }

    @Override
    protected Function<ServiceCategoryDto, ServiceCategory> getEntityCreateAndSaveFunction() {
        return (dto) -> serviceCategoryRepository.save(getEntityCreationFunction().apply(dto));
    }

    @Override
    protected Function<ServiceCategoryDto, ServiceCategory> getEntityCreationFunction() {
        return (serviceCategoryDto -> new ServiceCategory(
                serviceCategoryDto.getName(),
                serviceCategoryDto.getKnowledgeDomainDescriptor(),
                serviceCategoryDto.getKnowledgeLevelDescriptor()
        ));
    }

    @Override
    protected PatchFromDto<ServiceCategory, ServiceCategoryDto> getPuttingFunction() {
        return ((serviceCategory, serviceCategoryDto) -> {
            if (!serviceCategory.getKnowledgeDomainDescriptor().equals(serviceCategoryDto.getKnowledgeDomainDescriptor()))
                serviceCategory.setKnowledgeDomainDescriptor(serviceCategoryDto.getKnowledgeDomainDescriptor());
            if (!serviceCategory.getName().equals(serviceCategoryDto.getName()))
                serviceCategory.setName(serviceCategoryDto.getName());
            if (!serviceCategory.getKnowledgeLevelDescriptor().equals(serviceCategoryDto.getKnowledgeLevelDescriptor()))
                serviceCategory.setKnowledgeLevelDescriptor(serviceCategoryDto.getKnowledgeLevelDescriptor());
            return serviceCategory;
        });
    }

    @Override
    protected JpaRepository<ServiceCategory, Long> getRepository() {
        return serviceCategoryRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ServiceCategory> getSpecificationExecutor() {
        return serviceCategoryRepository;
    }

    @Override
    protected Specification<ServiceCategory> createSpecFromDto(ServiceCategoryDto serviceCategoryDto) {
        Long id = serviceCategoryDto.getId();
        String name = serviceCategoryDto.getName();
        Specification<ServiceCategory> specId = SpecificationUtils.createSpecification(ID_PATH_FUNCTION, id);
        Specification<ServiceCategory> specName = SpecificationUtils.createSpecification(root -> root.get("name"), name);
        return specId.and(specName);
    }
}
