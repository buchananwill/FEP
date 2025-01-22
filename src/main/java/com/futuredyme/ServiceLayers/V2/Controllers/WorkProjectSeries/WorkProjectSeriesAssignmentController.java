package com.futuredyme.ServiceLayers.V2.Controllers.WorkProjectSeries;

import com.futuredyme.Dto.CycleSubspansWithIndexAndDayOrdinalDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.DataSummaries.GenericTableRow;
import com.futuredyme.Dto.EventSource;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.WorkProjectAssignmentDto;
import com.futuredyme.Dto.Outlook.EventSourceOutlook;
import com.futuredyme.Dto.WorkTaskEventDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesAssignmentBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workProjectSeries/assignments")
public class WorkProjectSeriesAssignmentController {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesAssignmentController.class);

    protected Logger getLogger() {
        return logger;
    }

    private final WorkProjectAssignmentService workProjectAssignmentService;

    public WorkProjectSeriesAssignmentController(WorkProjectAssignmentService workProjectAssignmentService, WorkProjectSeriesAssignmentBatchService workProjectSeriesAssignmentBatchService) {
        this.workProjectAssignmentService = workProjectAssignmentService;
    }


    @GetMapping("/schedule/{scheduleId}")
    public ResponseEntity<GenericTableRecord<GenericTableRow<?>, CycleSubspansWithIndexAndDayOrdinalDto, WorkProjectAssignmentDto, String, Long, Long, Long>> getAssignmentTable(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(workProjectAssignmentService.getAssignmentTable(scheduleId));
    }

    @GetMapping("/schedule/{scheduleId}/asEvents")
    public ResponseEntity<List<WorkTaskEventDto>> getAssignmentsAsEvents(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(workProjectAssignmentService.getWorkTaskSeriesAsEvents(scheduleId));
    }

    @GetMapping("/schedule/{scheduleId}/asKnowledgeDomainEventSources")
    public ResponseEntity<List<EventSource<KnowledgeDomainDto>>> getKnowledgeDomainEventSource(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(workProjectAssignmentService.getWorkTaskSeriesAsEventsByKnowledgeDomain(scheduleId));
    }
    @GetMapping("/schedule/{scheduleId}/asKnowledgeDomainEventSourcesOutlook")
    public ResponseEntity<List<EventSourceOutlook<KnowledgeDomainDto>>> getKnowledgeDomainEventSourceOutlook(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(workProjectAssignmentService.getWorkTaskSeriesAsOutlookEventsByKnowledgeDomain(scheduleId));
    }


}
