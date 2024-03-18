package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskService;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workTasks")
//@Profile(UPDATE_ACADEMIC)
public class WorkTaskController {


    private final WorkTaskService workTaskService;

    public WorkTaskController(WorkTaskService workTaskService) {
        this.workTaskService = workTaskService;
    }

    @GetMapping("/{serviceCategoryId}/types")
    ResponseEntity<List<WorkTaskTypeDto>> getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(@PathVariable Long serviceCategoryId, @RequestParam(value = "knowledgeLevelOrdinal") Integer levelOrdinal) {
        return ResponseEntity.ok(workTaskService.getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(serviceCategoryId, levelOrdinal));
    }

    @GetMapping(value = "/types/graph")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypeGraph(@RequestParam(value = "typeNameLike") String typeNameLike) {
        GraphDto<WorkTaskTypeDto> graphDto = workTaskService.getWorkTaskTypeDtoGraphDto(typeNameLike);
        return ResponseEntity.ok(graphDto);
    }

    @PutMapping(value = "/types/graph")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> putWorkTaskTypeGraph(@RequestBody GraphDto<WorkTaskTypeDto> graphDto) {
        workTaskService.putWorkTaskTypeGraphDto(graphDto);
        return ResponseEntity.ok(graphDto);
    }
}
