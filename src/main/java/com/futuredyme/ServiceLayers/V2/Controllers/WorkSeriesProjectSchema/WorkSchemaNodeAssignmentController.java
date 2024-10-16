package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeAssignmentBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL + "/bundleAssignments")
public class WorkSchemaNodeAssignmentController extends AbstractCrudBatchController<
        WorkSchemaNodeAssignment,
        WorkSchemaNodeAssignmentDto,
        Long
        > {

    private static final Logger logger = LoggerFactory.getLogger(WorkSchemaNodeAssignmentController.class);

    private final WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService;
    private final WorkSchemaNodeAssignmentBatchService workSchemaNodeAssignmentBatchService;

    public WorkSchemaNodeAssignmentController(WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService, WorkSchemaNodeAssignmentBatchService workSchemaNodeAssignmentBatchService) {
        this.workSchemaNodeAssignmentService = workSchemaNodeAssignmentService;
        this.workSchemaNodeAssignmentBatchService = workSchemaNodeAssignmentBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BaseBatchService<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long> getBatchingService() {
        return workSchemaNodeAssignmentBatchService;
    }

    @Override
    protected BaseService<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long> getBaseService() {
        return workSchemaNodeAssignmentService;
    }

    @PostMapping("/byStringLongTupleList")
    public ResponseEntity<?> postAssignmentsByLongLongTupleList(@RequestBody List<LongLongTuple> assigmentList) {
        return ResponseEntity.ok(workSchemaNodeAssignmentService.postAssignments(assigmentList));
    }

}
