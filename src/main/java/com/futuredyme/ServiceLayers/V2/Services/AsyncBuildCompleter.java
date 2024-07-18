package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Entities.Calendar.ScheduleDto;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.FeasibilityReportFulfillment;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
@Async
public class AsyncBuildCompleter {

    @Async
    @Transactional
    public void completeBuild(Supplier<ScheduleBuilderBean> applicationContext, Supplier<WorkTaskTypeBandwidthLimitSource> limitSourceSupplier, ScheduleDto scheduleDto, boolean saveBuild) {
        ScheduleBuilderBean builderBean = applicationContext.get();
        builderBean.setWorkProjectSeriesSchemaBandwidthLimitSource(limitSourceSupplier.get());
        builderBean.completeScheduling(scheduleDto, saveBuild);
    }


    @Async
    @Transactional
    public void completeReport(FeasibilityReportDto feasibilityReport, FeasibilityReportFulfillment feasibilityReportFulfillment, Supplier<ScheduleBuilderBean> scheduleBuilderBeanSupplier) {
        feasibilityReportFulfillment.fulfillReport(scheduleBuilderBeanSupplier.get(), feasibilityReport);
    }
}
