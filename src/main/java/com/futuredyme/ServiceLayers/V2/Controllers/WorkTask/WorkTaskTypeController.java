package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask;

import com.futuredyme.Dto.Bespoke.IntersectionGeneratorMatrix;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.WorkTaskTypeResourceRequirementPostRequest;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workTaskTypes")
public class WorkTaskTypeController extends AbstractCrudBatchController<WorkTaskType, WorkTaskTypeDto, Long> {

    private final WorkTaskTypeService workTaskTypeService;

    public WorkTaskTypeController(WorkTaskTypeService workTaskTypeService, WorkTaskTypeBatchService workTaskTypeBatchService) {
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeBatchService = workTaskTypeBatchService;
    }

    private final WorkTaskTypeBatchService workTaskTypeBatchService;

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeController.class);

    @Override
    protected BaseBatchService<WorkTaskType, WorkTaskTypeDto, Long> getBatchingService() {
        return workTaskTypeBatchService;
    }

    @Override
    protected BaseService<WorkTaskType, WorkTaskTypeDto, Long> getBaseService() {
        return workTaskTypeService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }


    @PostMapping("/byWorkProjectSeriesSchemaIdList")
    public ResponseEntity<?> getWorkTaskTypesBySchemaIdList(@RequestBody List<UUID> uuidList) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workTaskTypeBatchService.getWorkTaskTypesBySchemaIdList(uuidList)),
                getLogger()
        );
    }

    @PostMapping("/generateFromIntersectionMatrix")
    public ResponseEntity<List<WorkTaskTypeDto>> generateWorkTaskTypesFromIntersectionMatrix(@RequestBody IntersectionGeneratorMatrix<KnowledgeDomainDto, KnowledgeLevelDto> intersectionGeneratorMatrix, @RequestParam(value = "validationTypeId") Long validationTypeId) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workTaskTypeService.generateWorkTaskTypeDtoListFromMatrix(intersectionGeneratorMatrix, validationTypeId)),
                getLogger()
        );
    }

    @GetMapping("/names")
    public ResponseEntity<List<WorkTaskTypeNameDto>> getWorkTaskTypeNames() {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workTaskTypeService.getNames()),
                getLogger()
        );
    }

    @PostMapping("/resourceRequirements")
    public ResponseEntity<List<WorkTaskTypeDto>> createResourceRequirementsWithMatrix(@RequestBody WorkTaskTypeResourceRequirementPostRequest request) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(workTaskTypeService.createResourceRequirements(request)),
                getLogger()
        );
    }
    @PostMapping("/resourceRequirementsList")
    public ResponseEntity<List<WorkTaskTypeDto>> createResourceRequirementsWithMatrixFromList(@RequestBody List<WorkTaskTypeResourceRequirementPostRequest> request) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(request.stream().map(workTaskTypeService::createResourceRequirements).flatMap(Collection::stream).toList()),
                getLogger()
        );
    }





}
