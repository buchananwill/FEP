package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.StaticDeliveryAllocationItemService;
import org.springframework.stereotype.Service;

@Service
public class StaticDeliveryAllocationItemBatchService extends AbstractBatchService<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> {

    private final StaticDeliveryAllocationItemService staticDeliveryAllocationItemService;

    public StaticDeliveryAllocationItemBatchService(StaticDeliveryAllocationItemService staticDeliveryAllocationItemService) {
        this.staticDeliveryAllocationItemService = staticDeliveryAllocationItemService;
    }

    @Override
    protected AbstractBaseService<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> getAbstractBaseService() {
        return staticDeliveryAllocationItemService;
    }
}
