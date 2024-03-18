package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDtoPutRequestBody;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskTypeService;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workTasks")
//@Profile(UPDATE_ACADEMIC)
public class WorkTaskController {




    private final WorkTaskTypeService workTaskTypeService;

    public WorkTaskController(WorkTaskTypeService workTaskTypeService, WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeClosureRepository workTaskTypeClosureRepository) {
        this.workTaskTypeService = workTaskTypeService;

    }



    @GetMapping("/{serviceCategoryId}/types")
    ResponseEntity<List<WorkTaskTypeDto>> getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(@PathVariable Long serviceCategoryId, @RequestParam(value = "knowledgeLevelOrdinal") Integer levelOrdinal) {
        return ResponseEntity.ok(workTaskTypeService.getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(serviceCategoryId, levelOrdinal));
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
