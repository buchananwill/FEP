package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.StaticDeliveryAllocationItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.StaticDeliveryAllocationItemBatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/staticDeliveryAllocationItems")
public class StaticDeliveryAllocationItemController extends AbstractCrudBatchController<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> {

    private static final Logger logger = LoggerFactory.getLogger(StaticDeliveryAllocationItemController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    private final StaticDeliveryAllocationItemService staticDeliveryAllocationItemService;
    private final StaticDeliveryAllocationItemBatchService staticDeliveryAllocationItemBatchService;

    public StaticDeliveryAllocationItemController(StaticDeliveryAllocationItemService staticDeliveryAllocationItemService, StaticDeliveryAllocationItemBatchService staticDeliveryAllocationItemBatchService) {
        this.staticDeliveryAllocationItemService = staticDeliveryAllocationItemService;
        this.staticDeliveryAllocationItemBatchService = staticDeliveryAllocationItemBatchService;
    }

    @Override
    protected BaseBatchService<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> getBatchingService() {
        return staticDeliveryAllocationItemBatchService;
    }

    @Override
    protected BaseService<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> getBaseService() {
        return staticDeliveryAllocationItemService;
    }

    @GetMapping("/staticAllocationTable/{cycleId}")
    public ResponseEntity<GenericTableRecord<WorkProjectSeriesSchemaDto, CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItemDto, UUID, Long, Long, Long>> getStaticAllocationTable(@PathVariable Long cycleId) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(staticDeliveryAllocationItemService.getTableDto(cycleId)),
                getLogger()
        );
    }
}
