package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    public SingletonBuildManager(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Transactional
    public void doBuild() {
        ScheduleBuilderBean builderBean = this.applicationContext.getBean(ScheduleBuilderBean.class);
        SchedulingWorkProjectSeriesCache workProjectSeriesCache = builderBean.getSchedulingCache();

    }
}
