package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskService;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workTasks")
//@Profile("update-academic")
public class WorkTaskController {


    private final WorkTaskService workTaskService;

    public WorkTaskController(WorkTaskService workTaskService) {
        this.workTaskService = workTaskService;
    }

    @GetMapping("/{serviceCategoryId}/types")
    ResponseEntity<List<WorkTaskTypeDto>> getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(@PathVariable Long serviceCategoryId, @RequestParam(value = "knowledgeLevelOrdinal") Integer levelOrdinal) {
        return ResponseEntity.ok(workTaskService.getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(serviceCategoryId, levelOrdinal));
    }
}
