package com.futuredyme.ServiceLayers.V2.Controllers.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Dto.WorkProjectWithSchemaLabelsDto;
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
public class WorkProjectSeriesController extends AbstractCrudBatchController<WorkProject, WorkProjectDto, Long> {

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
    protected BaseBatchService<WorkProject, WorkProjectDto, Long> getBatchingService() {
        return workProjectSeriesBatchService;
    }

    @Override
    protected BaseService<WorkProject, WorkProjectDto, Long> getBaseService() {
        return workProjectSeriesService;
    }

    @GetMapping("/byBuildMetricId/{id}")
    public ResponseEntity<List<WorkProjectWithSchemaLabelsDto>> getWorkProjectSeriesListByBuildMetricId(@PathVariable Long id) {
        return ResponseEntity.ok(workProjectSeriesService.getDtosByBuildMetricId(id));
    }
    @PostMapping("/byIdWithSchemaLabels")
    public ResponseEntity<List<WorkProjectWithSchemaLabelsDto>> getWorkProjectSeriesListByIdListWithSchemaLabels(@RequestBody List<Long> uuidList) {
        return ResponseEntity.ok(workProjectSeriesService.getDtosWithSchemaLabels(uuidList));
    }
}
