package com.futuredyme.ServiceLayers.V2.Controllers.WorkProject;

import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Dto.WorkProjectWithSchemaLabelsDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProject.WorkProjectBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProject.WorkProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workProject")
public class WorkProjectController extends AbstractCrudBatchController<WorkProject, WorkProjectDto, Long> {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectController.class);

    private final WorkProjectService workProjectService;

    private final WorkProjectBatchService workProjectBatchService;

    public WorkProjectController(WorkProjectService workProjectService, WorkProjectBatchService workProjectBatchService) {
        this.workProjectService = workProjectService;
        this.workProjectBatchService = workProjectBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BaseBatchService<WorkProject, WorkProjectDto, Long> getBatchingService() {
        return workProjectBatchService;
    }

    @Override
    protected BaseService<WorkProject, WorkProjectDto, Long> getBaseService() {
        return workProjectService;
    }

    @GetMapping("/byBuildMetricId/{id}")
    public ResponseEntity<List<WorkProjectWithSchemaLabelsDto>> getWorkProjectListByBuildMetricId(@PathVariable Long id) {
        return ResponseEntity.ok(workProjectService.getDtosByBuildMetricId(id));
    }
    @PostMapping("/byIdWithSchemaLabels")
    public ResponseEntity<List<WorkProjectWithSchemaLabelsDto>> getWorkProjectListByIdListWithSchemaLabels(@RequestBody List<Long> uuidList) {
        return ResponseEntity.ok(workProjectService.getDtosWithSchemaLabels(uuidList));
    }
}
