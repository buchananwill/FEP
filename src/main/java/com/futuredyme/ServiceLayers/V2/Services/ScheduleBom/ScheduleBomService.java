package com.futuredyme.ServiceLayers.V2.Services.ScheduleBom;

import com.futuredyme.Dto.ScheduleBom.*;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleConstraintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleBomService {

    private final CycleDataService cycleDataService;
    private final ScheduleConstraintService scheduleConstraintService;
    private final WorkPlanDataService workPlanDataService;
    private final WorkTypeDataService workTypeDataService;

    public ScheduleBomService(CycleDataService cycleDataService, ScheduleConstraintService scheduleConstraintService, WorkPlanDataService workPlanDataService, WorkTypeDataService workTypeDataService) {
        this.cycleDataService = cycleDataService;
        this.scheduleConstraintService = scheduleConstraintService;
        this.workPlanDataService = workPlanDataService;
        this.workTypeDataService = workTypeDataService;
    }

    @Transactional(readOnly = true)
    public ScheduleBom getScheduleBom(Long cycleId) {
        CycleData cycleData = cycleDataService.getCycleData(cycleId);
        WorkPlanData workPlanData = workPlanDataService.getWorkPlanData();
        WorkTypeData workTypeData = workTypeDataService.getWorkTypeData(workPlanData.getWorkProjectSeriesSchemaIdList());
        ScheduleBuildConstraintsCache providerConstraintsCache = scheduleConstraintService.getProviderConstraintsCache(workTypeData::getWorkTypeIndexFromId, workTypeData.getWorkTypeIdCollection(), workTypeData::getWorkTypeProviderRoleClassificationZeroIndex);
        ScheduleBuildConstraintsCache assetConstraintsCache = scheduleConstraintService.getAssetConstraintsCache(workTypeData::getWorkTypeIndexFromId, workTypeData.getWorkTypeIdCollection(), workTypeData::getWorkTypeAssetRoleClassificationZeroIndex);

        return new ScheduleBom(
                cycleData,
                providerConstraintsCache,
                assetConstraintsCache,
                workPlanData,
                workTypeData
        );
    }


    @Transactional
    public ScheduleBom getScheduleBom(ScheduleDto scheduleDto) {
        return getScheduleBom(scheduleDto.cycleId());
    }
}
