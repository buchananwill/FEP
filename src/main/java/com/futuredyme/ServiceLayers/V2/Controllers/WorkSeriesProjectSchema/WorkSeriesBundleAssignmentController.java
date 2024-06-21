package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Generic.Tertiary.WorkNodeAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Dto.Generic.Utility.StringLongTuple;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNodeAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL + "/bundleAssignments")
public class WorkSeriesBundleAssignmentController extends AbstractCrudControllerForBiIntersections<
        WorkSchemaNodeAssignment,
        WorkNodeAssignmentDto,
        Organization,
        Long,
        WorkSchemaNode,
        Long> {

    private static final Logger logger = LoggerFactory.getLogger(WorkSeriesBundleAssignmentController.class);

    private final WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService;

    public WorkSeriesBundleAssignmentController(WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService) {
        this.workSchemaNodeAssignmentService = workSchemaNodeAssignmentService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BiIntersectionService<WorkSchemaNodeAssignment, WorkNodeAssignmentDto, Organization, Long, WorkSchemaNode, Long> getIntersectionService() {
        return workSchemaNodeAssignmentService;
    }


    @PostMapping("/byStringLongTupleList")
    public ResponseEntity<?> postAssignmentsByLongLongTupleList(@RequestBody List<LongLongTuple> assigmentList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workSchemaNodeAssignmentService.postAssignments(assigmentList)),
                getLogger()
        );
    }

}
