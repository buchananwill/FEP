package com.futuredyme.ServiceLayers.V2.Controllers.WorkSchema;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.StaticDeliveryAllocationItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.WorkSchemaNode.StaticDeliveryAllocationItemBatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/staticDeliveryAllocationItems")
public class StaticDeliveryAllocationItemController {


    private final StaticDeliveryAllocationItemService staticDeliveryAllocationItemService;

    public StaticDeliveryAllocationItemController(StaticDeliveryAllocationItemService staticDeliveryAllocationItemService, StaticDeliveryAllocationItemBatchService staticDeliveryAllocationItemBatchService) {
        this.staticDeliveryAllocationItemService = staticDeliveryAllocationItemService;
    }

    @GetMapping("/staticAllocationTable/{cycleId}")
    public ResponseEntity<GenericTableRecord<WorkSchemaDto, CycleSubspanWithJoinsListDto, StaticDeliveryAllocationItemDto, Long, Long, Long, Long>> getStaticAllocationTable(@PathVariable Long cycleId) {
        return ResponseEntity.ok(staticDeliveryAllocationItemService.getTableDto(cycleId));
    }
}
