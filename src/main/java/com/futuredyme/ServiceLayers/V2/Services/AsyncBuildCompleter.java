package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.ReportStatus;
import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowGraphService;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Component
//@Async
public class AsyncBuildCompleter {

    private static final Logger log = LoggerFactory.getLogger(AsyncBuildCompleter.class);

    private final ScheduleRepository scheduleRepository;
    private final ResourceFlowGraphService resourceFlowGraphService;

    public AsyncBuildCompleter(ScheduleRepository scheduleRepository, ResourceFlowGraphService resourceFlowGraphService) {
        this.scheduleRepository = scheduleRepository;
        this.resourceFlowGraphService = resourceFlowGraphService;
    }

//    @Async
    @Transactional
    public void completeBuild(Supplier<ScheduleBuilderBean> scheduleBuilderBeanSupplier, ScheduleDto scheduleDto) {
//        CompletableFuture<Boolean> feasibilityReportCompletableFuture = completeReport();
//        feasibilityReportCompletableFuture.thenAccept(feasibilityReportFuture -> {
//            if (!feasibilityReportFuture) {
//            Schedule schedule = scheduleRepository.findById(scheduleDto.id()).orElseThrow();
//            schedule.setStatus(ReportStatus.FAIL);
//            scheduleRepository.saveAndFlush(schedule);
//        } else {
            ScheduleBuilderBean builderBean = scheduleBuilderBeanSupplier.get();
                try {
                    builderBean.completeScheduling(scheduleDto);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    log.error(Arrays.toString(e.getStackTrace()));
                    throw new RuntimeException(e);
                }
//            }});

    }


//    @Async
    @Transactional
    public CompletableFuture<Boolean> completeReport() {
        try {
            return CompletableFuture.completedFuture(resourceFlowGraphService.flowTestFullPlan().outcome()); // TODO add other feasibilities checks
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
