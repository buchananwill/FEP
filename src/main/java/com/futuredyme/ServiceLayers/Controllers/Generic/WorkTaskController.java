package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.Graph.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskTypeService;
import com.futuredyme.ServiceLayers.Dto.Generic.Types.WorkTaskTypeDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workTasks")
//@Profile(UPDATE_ACADEMIC)
public class WorkTaskController {




    private final WorkTaskTypeService workTaskTypeService;

    public WorkTaskController(WorkTaskTypeService workTaskTypeService) {
        this.workTaskTypeService = workTaskTypeService;

    }



    @GetMapping("/types")
    ResponseEntity<List<WorkTaskTypeDto>> getWorkTaskTypesByFilterCriteria(
            @RequestParam(value = "serviceCategoryId", required = false) Long serviceCategoryId,
            @RequestParam(value = "knowledgeDomain", required = false) Long knowledgeDomainId,
            @RequestParam(value = "knowledgeLevelOrdinal", required = false) Integer levelOrdinal,
            @RequestParam(value = "validationTypeId", required = false) Long validationTypeId
    ) {

        return ResponseEntity.ok(workTaskTypeService.findWithAndFilters(serviceCategoryId, knowledgeDomainId, levelOrdinal, validationTypeId));
    }

    @GetMapping(value = "/types/graph")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypeGraph(@RequestParam(value = "typeNameLike") String typeNameLike) {
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeService.getWorkTaskTypeDtoGraphDto(typeNameLike);
        return ResponseEntity.ok(graphDto);
    }

    @PutMapping(value = "/types/graph")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> putWorkTaskTypeGraph(@RequestBody GraphDtoPutRequestBody<WorkTaskTypeDto> graphDto) {
        GraphDto<WorkTaskTypeDto> workTaskTypeDtoGraphDto = workTaskTypeService.putWorkTaskTypeGraphDto(graphDto);
        return ResponseEntity.ok(workTaskTypeDtoGraphDto);
    }
}
