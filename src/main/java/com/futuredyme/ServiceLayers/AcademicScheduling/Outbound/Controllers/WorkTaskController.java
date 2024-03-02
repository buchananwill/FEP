package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Controllers;

import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services.WorkTaskService;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.WorkTaskTypeDto;
import org.springframework.beans.factory.annotation.Autowired;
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
