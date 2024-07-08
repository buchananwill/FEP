package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Sandbox.CoreTypes.KnowledgeDomainLimitReference;
import com.futuredyme.Scheduling.Build.Jank.BandwidthLimitFromKnowledgeDomainStringMap;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    private final KnowledgeDomainLimitReference knowledgeDomainLimitReference;

    public SingletonBuildManager(ApplicationContext applicationContext, KnowledgeDomainLimitReference knowledgeDomainLimitReference) {
        this.applicationContext = applicationContext;
        this.knowledgeDomainLimitReference = knowledgeDomainLimitReference;
    }

    @Transactional
    public void doBuild(Long cycleId) {
        ScheduleBuilderBean builderBean = this.applicationContext.getBean(ScheduleBuilderBean.class);
        builderBean.setWorkProjectSeriesSchemaBandwidthLimitSource(new BandwidthLimitFromKnowledgeDomainStringMap(knowledgeDomainLimitReference.getInitialLimitMap(), 10));
        Boolean outcome = builderBean.buildTimetableFromDatabase(cycleId);
        System.out.println(outcome);

    }
    @Transactional
    public BuildDataQueries mockBuild(Long cycleId) {
        ScheduleBuilderBean builderBean = this.applicationContext.getBean(ScheduleBuilderBean.class);
        builderBean.getTaskSourceBoxCache(cycleId);
        return new ScheduleBuilderBeanDataQueries(builderBean);
    }
}
