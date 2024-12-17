package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.function.Supplier;

@Component
//@Async
public class AsyncBuildCompleter {

    private static final Logger log = LoggerFactory.getLogger(AsyncBuildCompleter.class);
    private final SchedulingPostProcessor schedulingPostProcessor;

    public AsyncBuildCompleter(SchedulingPostProcessor schedulingPostProcessor) {
        this.schedulingPostProcessor = schedulingPostProcessor;
    }

//    @Async
//    @Transactional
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
                    SchedulingContext schedulingContext = builderBean.attemptScheduling(scheduleDto);
                    schedulingPostProcessor.processTerminatedScheduleAttempt(schedulingContext, scheduleDto);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    log.error(Arrays.toString(e.getStackTrace()));
                    throw new RuntimeException(e);
                }
//            }});

    }


//    @Async
//    @Transactional
//    public CompletableFuture<Boolean> completeReport() {
//        try {
//            return CompletableFuture.completedFuture(resourceFlowGraphService.flowTestFullPlan().outcome()); // TODO add other feasibilities checks
//        } catch (Exception e) {
//            log.error(e.getMessage());
//            throw new RuntimeException(e);
//        }
//    }
}
