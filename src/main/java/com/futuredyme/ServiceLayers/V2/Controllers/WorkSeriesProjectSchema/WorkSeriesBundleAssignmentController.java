package com.futuredyme.ServiceLayers.V2.Controllers.WorkSeriesProjectSchema;

import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.Dto.Generic.Utility.LongLongTuple;
import com.futuredyme.Dto.Generic.Utility.StringLongTuple;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSeriesBundleAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(WorkProjectSeriesSchemaController.WORK_PROJECT_SERIES_SCHEMA_URL + "/bundleAssignments")
public class WorkSeriesBundleAssignmentController extends AbstractCrudControllerForBiIntersections<
        WorkSeriesBundleAssignment,
        WorkSeriesBundleAssignmentDto,
        Organization,
        Long,
        WorkSeriesSchemaBundle,
        UUID> {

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
    protected BiIntersectionService<WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto, Organization, Long, WorkSeriesSchemaBundle, UUID> getIntersectionService() {
        return workSeriesBundleAssignmentService;
    }


    @PostMapping("/byStringLongTupleList")
    public ResponseEntity<?> postAssignmentsByLongLongTupleList(@RequestBody List<StringLongTuple> assigmentList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workSeriesBundleAssignmentService.postAssignments(assigmentList)),
                getLogger()
        );
    }

}
