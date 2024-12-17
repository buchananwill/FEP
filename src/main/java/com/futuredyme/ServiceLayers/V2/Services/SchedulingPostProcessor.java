package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.ScheduleStatus;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Factories.FactoryToEntityMapper;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Service
public class SchedulingPostProcessor {

    private final ScheduleRepository scheduleRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkProjectSeriesRepository workProjectSeriesRepository;

    public SchedulingPostProcessor(ScheduleRepository scheduleRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository,
                                   WorkProjectSeriesRepository workProjectSeriesRepository) {
        this.scheduleRepository = scheduleRepository;
        this.workProjectSeriesRepository = workProjectSeriesRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Transactional
    public void processTerminatedScheduleAttempt(SchedulingContext schedulingContext, ScheduleDto scheduleDto) {
        Schedule schedule = getSchedule(scheduleDto);
        updateScheduleStatus(schedulingContext, schedule);
        convertFactoriesToEntitiesAndSave(schedulingContext, schedule);
    }

    private static void updateScheduleStatus(SchedulingContext schedulingContext, Schedule schedule) {
        if (Optional.ofNullable(schedulingContext.getOutcome()).map(state -> state.equals(Auction.AuctionState.SUCCESS)).orElse(false)) {
            schedule.setStatus(ScheduleStatus.PASS);
        } else {
            schedule.setStatus(ScheduleStatus.FAIL);
        }
    }

    private void convertFactoriesToEntitiesAndSave(SchedulingContext schedulingContext, Schedule schedule) {
        Function<WorkProjectSeriesFactory, WorkProjectSeries> entityMapper = getFactoryToEntityMapper(schedule, schedulingContext);
        PartyBoxCache partyBoxCache = schedulingContext.getPartyBoxCache();

        schedulingContext.getScheduleBom().getWorkPlanData().getOrganizationDtoGraphDto()
                .nodes()
                .stream().map(DataNodeDto::data)
                .map(partyBoxCache::getBox)
                .toList();
        List<WorkProjectSeries> workProjectSeries = schedulingContext.getSchedulingLiveState()
                .getFactories()
                .stream()
                .map(entityMapper)
                .toList();
        workProjectSeriesRepository.saveAllAndFlush(workProjectSeries);

    }

    private Function<WorkProjectSeriesFactory, WorkProjectSeries> getFactoryToEntityMapper(Schedule schedule, SchedulingContext schedulingContext) {
        Map<Long, WorkProjectSeriesSchema> workProjectSeriesSchemaMap = MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaRepository.findAllById(schedulingContext.getWorkProjectSeriesSchemaIdSet()));
        return new FactoryToEntityMapper(schedule, workProjectSeriesSchemaMap);
    }

    private @NotNull Schedule getSchedule(ScheduleDto scheduleDto) {
        return scheduleRepository.findById(scheduleDto.getId()).orElseThrow();
    }
}
