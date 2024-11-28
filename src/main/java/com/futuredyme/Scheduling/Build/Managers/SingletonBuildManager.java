package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.ServiceLayers.V2.Services.AsyncBuildCompleter;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class SingletonBuildManager {

    private final ApplicationContext applicationContext;

    private final AsyncBuildCompleter asyncCompleter;

    public SingletonBuildManager(ApplicationContext applicationContext, AsyncBuildCompleter asyncCompleter) {
        this.applicationContext = applicationContext;
        this.asyncCompleter = asyncCompleter;
    }


    public ScheduleDto doBuild(ScheduleDto scheduleDto) {
        asyncCompleter.completeBuild(this::getBuilderBean, scheduleDto);
        return scheduleDto;
    }

    private @NotNull ScheduleBuilderBean getBuilderBean() {
        return this.applicationContext.getBean(ScheduleBuilderBean.class);
    }


}
