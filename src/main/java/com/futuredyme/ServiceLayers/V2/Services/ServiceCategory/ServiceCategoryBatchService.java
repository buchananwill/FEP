package com.futuredyme.ServiceLayers.V2.Services.ServiceCategory;

import com.futuredyme.Dto.Generic.Primary.ServiceCategoryDto;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class ServiceCategoryBatchService extends AbstractBatchService<ServiceCategory, ServiceCategoryDto, Long> {

    private final ServiceCategoryService serviceCategoryService;

    public ServiceCategoryBatchService(ServiceCategoryService serviceCategoryService) {
        this.serviceCategoryService = serviceCategoryService;
    }

    @Override
    protected AbstractBaseService<ServiceCategory, ServiceCategoryDto, Long> getAbstractBaseService() {
        return serviceCategoryService;
    }
}
