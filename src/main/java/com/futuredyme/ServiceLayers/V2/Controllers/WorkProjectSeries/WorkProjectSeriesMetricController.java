package com.futuredyme.ServiceLayers.V2.Controllers.WorkProjectSeries;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Dto.WorkProjectSeriesWithSchemaLabelsDto;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Dto.WorkProjectSeriesMetricDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesMetricBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesMetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workProjectSeries/metrics")
public class WorkProjectSeriesMetricController extends AbstractCrudBatchController<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesMetricController.class);

    private final WorkProjectSeriesMetricService workProjectSeriesMetricService;

    private final WorkProjectSeriesMetricBatchService workProjectSeriesMetricBatchService;

    public WorkProjectSeriesMetricController(WorkProjectSeriesMetricService workProjectSeriesMetricService, WorkProjectSeriesMetricBatchService workProjectSeriesMetricBatchService) {
        this.workProjectSeriesMetricService = workProjectSeriesMetricService;
        this.workProjectSeriesMetricBatchService = workProjectSeriesMetricBatchService;
    }

    @Override
    protected BaseBatchService<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> getBatchingService() {
        return workProjectSeriesMetricBatchService;
    }

    @Override
    protected BaseService<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> getBaseService() {
        return workProjectSeriesMetricService;
    }

    @GetMapping("/heatMapTable/{buildMetricId}")
    public ResponseEntity<GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>>> getMetricListWithScheduleId(@PathVariable Long buildMetricId) {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesMetricService.getWorkProjectSeriesMetricTable(buildMetricId)),
                getLogger()
        );
    }

    @PostMapping("/heatMapTable")
    public ResponseEntity<GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>>> getHeatMapTableWithWorkProjectSeriesIdList(@RequestBody List<UUID> workProjectSeriesIdList) {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesMetricService.getWorkProjectSeriesMetricTableWithWorkProjectSeriesIdList(workProjectSeriesIdList)),
                getLogger()
        );
    }

}
