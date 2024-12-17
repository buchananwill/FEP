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
    private final WorkTaskTypeDataService workTaskTypeDataService;

    public ScheduleBomService(CycleDataService cycleDataService, ScheduleConstraintService scheduleConstraintService, WorkPlanDataService workPlanDataService, WorkTaskTypeDataService workTaskTypeDataService) {
        this.cycleDataService = cycleDataService;
        this.scheduleConstraintService = scheduleConstraintService;
        this.workPlanDataService = workPlanDataService;
        this.workTaskTypeDataService = workTaskTypeDataService;
    }

    @Transactional(readOnly = true)
    public ScheduleBom getScheduleBom(Long cycleId) {
        CycleData cycleData = cycleDataService.getCycleData(cycleId);
        WorkPlanData workPlanData = workPlanDataService.getWorkPlanData();
        WorkTaskTypeData workTaskTypeData = workTaskTypeDataService.getWorkTaskTypeData(workPlanData.getWorkProjectSeriesSchemaIdList());
        ScheduleBuildConstraintsCache providerConstraintsCache = scheduleConstraintService.getProviderConstraintsCache(workTaskTypeData::getWorkTaskTypeIndexFromId, workTaskTypeData.getWorkTaskTypeIdCollection(), workTaskTypeData::getWorkTaskTypeProviderRoleClassificationZeroIndex);
        ScheduleBuildConstraintsCache assetConstraintsCache = scheduleConstraintService.getAssetConstraintsCache(workTaskTypeData::getWorkTaskTypeIndexFromId, workTaskTypeData.getWorkTaskTypeIdCollection(), workTaskTypeData::getWorkTaskTypeAssetRoleClassificationZeroIndex);

        return new ScheduleBom(
                cycleData,
                providerConstraintsCache,
                assetConstraintsCache,
                workPlanData,
                workTaskTypeData
        );
    }


    @Transactional
    public ScheduleBom getScheduleBom(ScheduleDto scheduleDto) {
        return getScheduleBom(scheduleDto.cycleId());
    }
}
