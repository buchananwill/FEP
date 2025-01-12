package com.futuredyme.ServiceLayers.V2.Controllers.Metrics;

import com.futuredyme.EntityViews.TaskSourceEntitySummary;
import com.futuredyme.Dto.TaskSourceEntitySummaryDto;
import com.futuredyme.EntityViews.TaskSourceEntitySummaryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task-source-entity-summaries")
public class TaskSourceEntitySummaryController {

    private final TaskSourceEntitySummaryRepository taskSourceEntitySummaryRepository;

    public TaskSourceEntitySummaryController(TaskSourceEntitySummaryRepository taskSourceEntitySummaryRepository) {
        this.taskSourceEntitySummaryRepository = taskSourceEntitySummaryRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskSourceEntitySummaryDto> getSummary(@PathVariable Long id) {
        return ResponseEntity.ok(taskSourceEntitySummaryRepository.findById(id).map(TaskSourceEntitySummary::convertToDto).orElseThrow());
    }
    @PostMapping()
    public ResponseEntity<List<TaskSourceEntitySummaryDto>> getSummaries(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(taskSourceEntitySummaryRepository.findAllById(ids).stream().map(TaskSourceEntitySummary::convertToDto).toList());
    }

}
