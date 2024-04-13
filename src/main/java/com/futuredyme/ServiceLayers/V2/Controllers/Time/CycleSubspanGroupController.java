package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(ApiV2.API_V_2 + "/time/cycleSubspanGroups")
@RestController
public class CycleSubspanGroupController extends AbstractCrudControllerForCollections<CycleSubspanGroup, CycleSubspanGroupDto, Long, CycleSubspanJoin, CycleSubspan, Long, CycleSubspanJoinDto> {

    private final CycleSubspanGroupService cycleSubspanGroupService;

    private static final Logger logger = LoggerFactory.getLogger(CycleSubspanGroupController.class);

    public CycleSubspanGroupController(CycleSubspanGroupService cycleSubspanGroupService) {
        this.cycleSubspanGroupService = cycleSubspanGroupService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<CycleSubspanGroup, Long, CycleSubspanJoin, CycleSubspan, Long, CycleSubspanGroupDto, CycleSubspanJoinDto> getCollectionBatchService() {
        return cycleSubspanGroupService;
    }
}
