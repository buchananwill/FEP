package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Calendar.ScheduleDto;
import com.futuredyme.Sandbox.CoreTypes.KnowledgeDomainLimitReference;
import com.futuredyme.Scheduling.Build.Jank.BandwidthLimitFromKnowledgeDomainStringMap;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.ServiceLayers.V2.Services.AsyncBuildCompleter;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    private final KnowledgeDomainLimitReference knowledgeDomainLimitReference;

    private final AsyncBuildCompleter asyncBuildCompleter;

    public SingletonBuildManager(ApplicationContext applicationContext, KnowledgeDomainLimitReference knowledgeDomainLimitReference, AsyncBuildCompleter asyncBuildCompleter) {
        this.applicationContext = applicationContext;
        this.knowledgeDomainLimitReference = knowledgeDomainLimitReference;
        this.asyncBuildCompleter = asyncBuildCompleter;
    }


    public ScheduleDto doBuild(Long cycleId, boolean saveBuild) {
        ScheduleBuilderBean builderBean = getBuilderBean();
        builderBean.setWorkProjectSeriesSchemaBandwidthLimitSource(getLimitSource());
        Schedule schedule = builderBean.initializeSchedule(cycleId, saveBuild);
        ScheduleDto scheduleDto = schedule.convertToDto();
        asyncBuildCompleter.completeBuild(this::getBuilderBean, this::getLimitSource, scheduleDto, saveBuild);
        return scheduleDto;
    }

    private @NotNull BandwidthLimitFromKnowledgeDomainStringMap getLimitSource() {
        return new BandwidthLimitFromKnowledgeDomainStringMap(knowledgeDomainLimitReference.getInitialLimitMap(), 10);
    }

    private @NotNull ScheduleBuilderBean getBuilderBean() {
        return this.applicationContext.getBean(ScheduleBuilderBean.class);
    }

    @Transactional
    public BuildDataQueries mockBuild(Long cycleId) {
        ScheduleBuilderBean builderBean = getBuilderBean();
        return new ScheduleBuilderBeanDataQueries(builderBean, cycleId);
    }


}
