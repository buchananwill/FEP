package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Calendar.ScheduleDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Sandbox.CoreTypes.KnowledgeDomainLimitReference;
import com.futuredyme.Scheduling.Build.Jank.BandwidthLimitFromKnowledgeDomainStringMap;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import com.futuredyme.ServiceLayers.V2.Services.AsyncBuildCompleter;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.FeasibilityReportFulfillment;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    private final KnowledgeDomainLimitReference knowledgeDomainLimitReference;

    private final AsyncBuildCompleter asyncCompleter;



    public SingletonBuildManager(ApplicationContext applicationContext, KnowledgeDomainLimitReference knowledgeDomainLimitReference, AsyncBuildCompleter asyncCompleter) {
        this.applicationContext = applicationContext;
        this.knowledgeDomainLimitReference = knowledgeDomainLimitReference;
        this.asyncCompleter = asyncCompleter;
    }


    public ScheduleDto doBuild(Long cycleId, boolean saveBuild) {
        ScheduleBuilderBean builderBean = getBuilderBean();
        builderBean.setWorkProjectSeriesSchemaBandwidthLimitSource(getLimitSource());
        Schedule schedule = builderBean.initializeSchedule(cycleId, saveBuild);
        ScheduleDto scheduleDto = schedule.convertToDto();
        asyncCompleter.completeBuild(this::getBuilderBean, this::getLimitSource, scheduleDto, saveBuild);
        return scheduleDto;
    }

    private @NotNull BandwidthLimitFromKnowledgeDomainStringMap getLimitSource() {
        return new BandwidthLimitFromKnowledgeDomainStringMap(knowledgeDomainLimitReference.getInitialLimitMap(), 10);
    }

    private @NotNull ScheduleBuilderBean getBuilderBean() {
        return this.applicationContext.getBean(ScheduleBuilderBean.class);
    }

    @Transactional
    public FeasibilityReport createAndSaveReport(Long cycleId, FeasibilityReportRepository feasibilityReportRepository) {
        return feasibilityReportRepository.saveAndFlush(getBuilderBean().getFeasibilityReport(cycleId));
    }


    public void completeReport(FeasibilityReportDto feasibilityReport, FeasibilityReportFulfillment feasibilityReportFulfillment) {
        asyncCompleter.completeReport(feasibilityReport, feasibilityReportFulfillment, this::getBuilderBean);
    }


}
