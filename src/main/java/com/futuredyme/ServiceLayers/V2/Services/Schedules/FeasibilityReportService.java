package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FullReportDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.FeasibilityReportFulfillment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Function;

@Service
public class FeasibilityReportService extends AbstractBaseService<FeasibilityReport, FeasibilityReportDto, Long> {

    private final SingletonBuildManager singletonBuildManager;
    private final FeasibilityReportRepository feasibilityReportRepository;


    public FeasibilityReportService(
            SingletonBuildManager singletonBuildManager,
            FeasibilityReportRepository feasibilityReportRepository,
            FeasibilityReportFulfillment feasibilityReportFulfillment
    ) {
        this.singletonBuildManager = singletonBuildManager;
        this.feasibilityReportRepository = feasibilityReportRepository;
    }

    public FeasibilityReportDto produceFeasibilityReport(Long cycleId) {
        FeasibilityReport savedReport = singletonBuildManager.createAndSaveReport(cycleId, feasibilityReportRepository);
        FeasibilityReportDto feasibilityReportDto = savedReport.convertToDto();
        singletonBuildManager.completeReport(feasibilityReportDto);
        return feasibilityReportDto;
    }


    @Transactional(readOnly = true)
    public FullReportDto getFullFeasibilityReport(Long feasibilityReportId) {
        return feasibilityReportRepository.findById(feasibilityReportId).orElseThrow().convertToFullDto();
    }

    @Override
    protected Function<FeasibilityReportDto, FeasibilityReport> getEntityCreationFunction() {
        return feasibilityReportDto -> {
            FeasibilityReportDto producedFeasibilityReport = produceFeasibilityReport(feasibilityReportDto.cycleId());
            return feasibilityReportRepository.findById(producedFeasibilityReport.id()).orElseThrow();
        };
    }

    @Override
    protected PatchFromDto<FeasibilityReport, FeasibilityReportDto> getPatchingFunction() {
        return (feasibilityReport, feasibilityReportDto) -> feasibilityReport;
    }

    @Override
    protected JpaRepository<FeasibilityReport, Long> getRepository() {
        return feasibilityReportRepository;
    }

    @Override
    protected JpaSpecificationExecutor<FeasibilityReport> getSpecificationExecutor() {
        return feasibilityReportRepository;
    }
}
