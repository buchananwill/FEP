package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.AutoBuildParametersDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import com.futuredyme.ServiceLayers.V2.Services.AsyncBuildCompleter;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    private final AsyncBuildCompleter asyncCompleter;

    public SingletonBuildManager(ApplicationContext applicationContext, AsyncBuildCompleter asyncCompleter) {
        this.applicationContext = applicationContext;
        this.asyncCompleter = asyncCompleter;
    }


    public ScheduleDto doBuild(Long cycleId, AutoBuildParametersDto autoBuildParametersDto) {
        ScheduleBuilderBean builderBean = getBuilderBean();

        Schedule schedule = builderBean.initializeSchedule(cycleId, autoBuildParametersDto);
        ScheduleDto scheduleDto = schedule.convertToDto();
        asyncCompleter.completeBuild(this::getBuilderBean, scheduleDto);
        return scheduleDto;
    }

    private @NotNull ScheduleBuilderBean getBuilderBean() {
        return this.applicationContext.getBean(ScheduleBuilderBean.class);
    }

    @Transactional
    public FeasibilityReport createAndSaveReport(@NotNull Long cycleId, FeasibilityReportRepository feasibilityReportRepository) {
        return feasibilityReportRepository.saveAndFlush(getBuilderBean().getFeasibilityReport(cycleId));
    }


    public void completeReport(FeasibilityReportDto feasibilityReport) {
        asyncCompleter.completeReport(feasibilityReport, this::getBuilderBean);
    }


}
