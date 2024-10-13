package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Dto.ResourceRequirementItemDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.ResourceRequirementItemBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.ResourceRequirementItemService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(ApiV2.API_V_2 + "/workTaskTypes/resourceRequirements")
public class ResourceRequirementItemController extends AbstractCrudBatchController<ResourceRequirementItem, ResourceRequirementItemDto, Long> {
    private final ResourceRequirementItemBatchService resourceRequirementItemBatchService;
    private final ResourceRequirementItemService resourceRequirementItemService;

    @Override
    protected Logger getLogger() {
        return log;
    }

    public ResourceRequirementItemController(ResourceRequirementItemBatchService resourceRequirementItemBatchService, ResourceRequirementItemService resourceRequirementItemService) {
        super();
        this.resourceRequirementItemBatchService = resourceRequirementItemBatchService;
        this.resourceRequirementItemService = resourceRequirementItemService;
    }

    @Override
    protected BaseBatchService<ResourceRequirementItem, ResourceRequirementItemDto, Long> getBatchingService() {
        return resourceRequirementItemBatchService;
    }

    @Override
    protected BaseService<ResourceRequirementItem, ResourceRequirementItemDto, Long> getBaseService() {
        return resourceRequirementItemService;
    }
}
