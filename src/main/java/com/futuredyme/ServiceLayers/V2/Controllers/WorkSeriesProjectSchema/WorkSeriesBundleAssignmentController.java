package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Generic.Secondary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSeriesBundleAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL + "/bundleAssignments")
public class WorkSeriesBundleAssignmentController extends AbstractCrudControllerForIntersections<
        WorkSeriesBundleAssignment,
        WorkSeriesBundleAssignmentDto,
        Organization,
        Long,
        WorkSeriesSchemaBundle,
        Long> {

    private static final Logger logger = LoggerFactory.getLogger(WorkSeriesBundleAssignmentController.class);

    private final WorkSeriesBundleAssignmentService workSeriesBundleAssignmentService;

    public WorkSeriesBundleAssignmentController(WorkSeriesBundleAssignmentService workSeriesBundleAssignmentService) {
        this.workSeriesBundleAssignmentService = workSeriesBundleAssignmentService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected IntersectionService<Organization, Long, WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto, WorkSeriesSchemaBundle, Long> getIntersectionService() {
        return workSeriesBundleAssignmentService;
    }

    @GetMapping("/byOrganizationType/{organizationType}")
    public ResponseEntity<?> getAssignmentsByOrganizationType(@PathVariable Long organizationType) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workSeriesBundleAssignmentService.getAssignmentsByOrgTypeId(organizationType))
        );
    }

    @PostMapping("/byLongLongTupleList")
    public ResponseEntity<?> postAssignmentsByLongLongTupleList(@RequestBody List<LongLongTuple> assigmentList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workSeriesBundleAssignmentService.postAssignments(assigmentList))
        );
    }

}
