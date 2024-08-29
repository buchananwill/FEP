package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.ReportStatus;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.FeasibilityReportFulfillment;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Component
@Async
public class AsyncBuildCompleter {

    private static final Logger log = LoggerFactory.getLogger(AsyncBuildCompleter.class);
    private final FeasibilityReportRepository feasibilityReportRepository;

    private final FeasibilityReportFulfillment feasibilityReportFulfillment;

    private final ScheduleRepository scheduleRepository;

    public AsyncBuildCompleter(FeasibilityReportRepository feasibilityReportRepository, FeasibilityReportFulfillment feasibilityReportFulfillment, ScheduleRepository scheduleRepository) {
        this.feasibilityReportRepository = feasibilityReportRepository;
        this.feasibilityReportFulfillment = feasibilityReportFulfillment;
        this.scheduleRepository = scheduleRepository;
    }

    @Async
    @Transactional
    public void completeBuild(Supplier<ScheduleBuilderBean> scheduleBuilderBeanSupplier, Supplier<WorkTaskTypeBandwidthLimitSource> limitSourceSupplier, ScheduleDto scheduleDto) {
        FeasibilityReport feasibilityReport = scheduleBuilderBeanSupplier.get().getFeasibilityReport(scheduleDto.cycleId());
        FeasibilityReportDto feasibilityReportDto = feasibilityReportRepository.saveAndFlush(feasibilityReport).convertToDto();
        CompletableFuture<FeasibilityReport> feasibilityReportCompletableFuture = completeReport(feasibilityReportDto, scheduleBuilderBeanSupplier);
        feasibilityReportCompletableFuture.thenAccept(feasibilityReportFuture -> {
            FullReportDto fullReportDto = feasibilityReportFuture.convertToFullDto();
            if (!fullReportDto.getPasses()) {
            Schedule schedule = scheduleRepository.findById(scheduleDto.id()).orElseThrow();
            schedule.setStatus(ReportStatus.FAIL);
            scheduleRepository.saveAndFlush(schedule);
        } else {
            ScheduleBuilderBean builderBean = scheduleBuilderBeanSupplier.get();
            builderBean.setWorkProjectSeriesSchemaBandwidthLimitSource(limitSourceSupplier.get());
                try {
                    builderBean.completeScheduling(scheduleDto);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    log.error(Arrays.toString(e.getStackTrace()));
                    throw new RuntimeException(e);
                }
            }});

    }


    @Async
    @Transactional
    public CompletableFuture<FeasibilityReport> completeReport(FeasibilityReportDto feasibilityReport, Supplier<ScheduleBuilderBean> scheduleBuilderBeanSupplier) {
        try {
            return CompletableFuture.completedFuture( feasibilityReportFulfillment.fulfillReport(scheduleBuilderBeanSupplier.get(), feasibilityReport));
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
