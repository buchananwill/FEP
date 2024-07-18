package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Calendar.ScheduleDto;
import com.futuredyme.Sandbox.CoreTypes.KnowledgeDomainLimitReference;
import com.futuredyme.Scheduling.Build.Jank.BandwidthLimitFromKnowledgeDomainStringMap;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.ServiceLayers.V2.Services.AsyncTransactionBean;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    private final KnowledgeDomainLimitReference knowledgeDomainLimitReference;

    private final AsyncTransactionBean asyncTransactionBean;

    public SingletonBuildManager(ApplicationContext applicationContext, KnowledgeDomainLimitReference knowledgeDomainLimitReference, AsyncTransactionBean asyncTransactionBean) {
        this.applicationContext = applicationContext;
        this.knowledgeDomainLimitReference = knowledgeDomainLimitReference;
        this.asyncTransactionBean = asyncTransactionBean;
    }


    public ScheduleDto doBuild(Long cycleId, boolean saveBuild) {
        ScheduleBuilderBean builderBean = this.applicationContext.getBean(ScheduleBuilderBean.class);
        builderBean.setWorkProjectSeriesSchemaBandwidthLimitSource(new BandwidthLimitFromKnowledgeDomainStringMap(knowledgeDomainLimitReference.getInitialLimitMap(), 10));
        Schedule schedule = builderBean.initializeSchedule(cycleId, saveBuild);
        ScheduleDto scheduleDto = schedule.convertToDto();
        asyncTransactionBean.launchTransaction(() -> builderBean.completeScheduling(scheduleDto, saveBuild));
        return scheduleDto;
    }
    @Transactional
    public BuildDataQueries mockBuild(Long cycleId) {
        ScheduleBuilderBean builderBean = this.applicationContext.getBean(ScheduleBuilderBean.class);
        return new ScheduleBuilderBeanDataQueries(builderBean, cycleId);
    }
}
