package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskTypeServiceV1;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workTasks")
//@Profile(UPDATE_ACADEMIC)
public class WorkTaskController {




    private final WorkTaskTypeServiceV1 workTaskTypeServiceV1;

    public WorkTaskController(WorkTaskTypeServiceV1 workTaskTypeServiceV1) {
        this.workTaskTypeServiceV1 = workTaskTypeServiceV1;

    }



    @GetMapping("/types")
    ResponseEntity<List<WorkTaskTypeDto>> getWorkTaskTypesByFilterCriteria(
            @RequestParam(value = "serviceCategoryId", required = false) Long serviceCategoryId,
            @RequestParam(value = "knowledgeDomain", required = false) Long knowledgeDomainId,
            @RequestParam(value = "knowledgeLevelOrdinal", required = false) Integer levelOrdinal,
            @RequestParam(value = "validationTypeId", required = false) Long validationTypeId
    ) {

        return ResponseEntity.ok(workTaskTypeServiceV1.findWithAndFilters(serviceCategoryId, knowledgeDomainId, levelOrdinal, validationTypeId));
    }

    @GetMapping(value = "/types/graph")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypeGraph(@RequestParam(value = "typeNameLike") String typeNameLike) {
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeServiceV1.getWorkTaskTypeDtoGraphDto(typeNameLike);
        return ResponseEntity.ok(graphDto);
    }

    @PutMapping(value = "/types/graph")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> putWorkTaskTypeGraph(@RequestBody GraphDtoPutRequestBody<WorkTaskTypeDto> graphDto) {
        GraphDto<WorkTaskTypeDto> workTaskTypeDtoGraphDto = workTaskTypeServiceV1.putWorkTaskTypeGraphDto(graphDto);
        return ResponseEntity.ok(workTaskTypeDtoGraphDto);
    }
}
