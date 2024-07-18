package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeasibilityReportService {

    private final SingletonBuildManager singletonBuildManager;
    private final FeasibilityReportRepository feasibilityReportRepository;
    private final FeasibilityReportFulfillment feasibilityReportFulfillment;


    public FeasibilityReportService(
            SingletonBuildManager singletonBuildManager,
            FeasibilityReportRepository feasibilityReportRepository,
            FeasibilityReportFulfillment feasibilityReportFulfillment
    ) {
        this.singletonBuildManager = singletonBuildManager;
        this.feasibilityReportRepository = feasibilityReportRepository;
        this.feasibilityReportFulfillment = feasibilityReportFulfillment;
    }

    public FeasibilityReportDto produceFeasibilityReport(Long cycleId) {
        FeasibilityReport savedReport = singletonBuildManager.createAndSaveReport(cycleId, feasibilityReportRepository);
        FeasibilityReportDto feasibilityReportDto = savedReport.convertToDto();
        singletonBuildManager.completeReport(feasibilityReportDto, feasibilityReportFulfillment);
        return feasibilityReportDto;
    }


    @Transactional(readOnly = true)
    public FullReportDto getFullFeasibilityReport(Long feasibilityReportId) {
        FullReportDto fullReportDto = feasibilityReportRepository.findById(feasibilityReportId).orElseThrow().convertToFullDto();
        return fullReportDto;
    }

}
