package com.futuredyme.ServiceLayers.V2.Controllers.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Dto.WorkProjectSeriesWithSchemaLabelsDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workProjectSeries")
public class WorkProjectSeriesController extends AbstractCrudBatchController<WorkProjectSeries, WorkProjectSeriesDto, UUID> {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesController.class);

    private final WorkProjectSeriesService workProjectSeriesService;

    private final WorkProjectSeriesBatchService workProjectSeriesBatchService;

    public WorkProjectSeriesController(WorkProjectSeriesService workProjectSeriesService, WorkProjectSeriesBatchService workProjectSeriesBatchService) {
        this.workProjectSeriesService = workProjectSeriesService;
        this.workProjectSeriesBatchService = workProjectSeriesBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BaseBatchService<WorkProjectSeries, WorkProjectSeriesDto, UUID> getBatchingService() {
        return workProjectSeriesBatchService;
    }

    @Override
    protected BaseService<WorkProjectSeries, WorkProjectSeriesDto, UUID> getBaseService() {
        return workProjectSeriesService;
    }

    @GetMapping("/byBuildMetricId/{id}")
    public ResponseEntity<List<WorkProjectSeriesWithSchemaLabelsDto>> getWorkProjectSeriesListByBuildMetricId(@PathVariable UUID id) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workProjectSeriesService.getDtosByBuildMetricId(id)),
                getLogger()
        );
    }
    @PostMapping("/byIdWithSchemaLabels")
    public ResponseEntity<List<WorkProjectSeriesWithSchemaLabelsDto>> getWorkProjectSeriesListByIdListWithSchemaLabels(@RequestBody List<UUID> uuidList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workProjectSeriesService.getDtosWithSchemaLabels(uuidList)),
                getLogger()
        );
    }
}
