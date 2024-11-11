package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Dto.ResourceRequirementItemDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class ResourceRequirementItemBatchService extends AbstractBatchService<ResourceRequirementItem, ResourceRequirementItemDto, Long> {

    private final ResourceRequirementItemService resourceRequirementItemService;

    public ResourceRequirementItemBatchService(ResourceRequirementItemService resourceRequirementItemService) {
        super();
        this.resourceRequirementItemService = resourceRequirementItemService;
    }

    @Override
    protected AbstractBaseService<ResourceRequirementItem, ResourceRequirementItemDto, Long> getAbstractBaseService() {
        return resourceRequirementItemService;
    }
}
