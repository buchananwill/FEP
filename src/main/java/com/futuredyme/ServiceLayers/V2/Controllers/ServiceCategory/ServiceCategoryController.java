package com.futuredyme.ServiceLayers.V2.Controllers.ServiceCategory;

import com.futuredyme.Dto.Generic.Primary.ServiceCategoryDto;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.ServiceCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(ApiV2.API_V_2 + "/serviceCategories")
@RestController
public class ServiceCategoryController extends AbstractCrudController<ServiceCategory, ServiceCategoryDto, Long> {

    private static final Logger logger = LoggerFactory.getLogger(ServiceCategoryController.class);

    private final ServiceCategoryService serviceCategoryService;

    public ServiceCategoryController(ServiceCategoryService serviceCategoryService) {
        this.serviceCategoryService = serviceCategoryService;
    }

    @Override
    protected BaseService<ServiceCategory, ServiceCategoryDto, Long> getBaseService() {
        return serviceCategoryService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
