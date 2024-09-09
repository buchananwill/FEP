package com.futuredyme.ServiceLayers.V2.Controllers.WorkProjectSeries;

import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.DataSummaries.GenericTableRow;
import com.futuredyme.Dto.EventSource;
import com.futuredyme.Dto.Generic.Event;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;
import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import com.futuredyme.Dto.Outlook.EventSourceOutlook;
import com.futuredyme.Dto.WorkTaskSeriesEventDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesAssignmentBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesAssignmentService;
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
public class WorkProjectSeriesAssignmentController extends AbstractCrudBatchController<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {

    private static final Logger logger = LoggerFactory.getLogger(WorkProjectSeriesAssignmentController.class);

    @Override
    protected Logger getLogger() {
        return logger;
    }

    private final WorkProjectSeriesAssignmentService workProjectSeriesAssignmentService;

    private final WorkProjectSeriesAssignmentBatchService workProjectSeriesAssignmentBatchService;

    public WorkProjectSeriesAssignmentController(WorkProjectSeriesAssignmentService workProjectSeriesAssignmentService, WorkProjectSeriesAssignmentBatchService workProjectSeriesAssignmentBatchService) {
        this.workProjectSeriesAssignmentService = workProjectSeriesAssignmentService;
        this.workProjectSeriesAssignmentBatchService = workProjectSeriesAssignmentBatchService;
    }

    @Override
    protected BaseBatchService<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> getBatchingService() {
        return workProjectSeriesAssignmentBatchService;
    }

    @Override
    protected BaseService<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> getBaseService() {
        return workProjectSeriesAssignmentService;
    }

    @GetMapping("/schedule/{scheduleId}")
    public ResponseEntity<GenericTableRecord<GenericTableRow<?>, CycleSubspanDto, WorkProjectSeriesAssignmentDto, String, Long, Long, Long>> getAssignmentTable(@PathVariable Long scheduleId) {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesAssignmentService.getAssignmentTable(scheduleId)),
                getLogger()
        );
    }

    @GetMapping("/schedule/{scheduleId}/asEvents")
    public ResponseEntity<List<WorkTaskSeriesEventDto>> getAssignmentsAsEvents(@PathVariable Long scheduleId) {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesAssignmentService.getWorkTaskSeriesAsEvents(scheduleId)),
                getLogger()
        );
    }

    @GetMapping("/schedule/{scheduleId}/asKnowledgeDomainEventSources")
    public ResponseEntity<List<EventSource<KnowledgeDomainDto>>> getKnowledgeDomainEventSource(@PathVariable Long scheduleId) {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesAssignmentService.getWorkTaskSeriesAsEventsByKnowledgeDomain(scheduleId)),
                getLogger()
        );
    }
    @GetMapping("/schedule/{scheduleId}/asKnowledgeDomainEventSourcesOutlook")
    public ResponseEntity<List<EventSourceOutlook<KnowledgeDomainDto>>> getKnowledgeDomainEventSourceOutlook(@PathVariable Long scheduleId) {
        return processResponseWithNotFoundSadPath(
                () -> ResponseEntity.ok(workProjectSeriesAssignmentService.getWorkTaskSeriesAsOutlookEventsByKnowledgeDomain(scheduleId)),
                getLogger()
        );
    }


}
