package com.futuredyme.ServiceLayers.V2.Controllers.WorkProjectSeries;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.WorkProjectSeriesWithSchemaLabelsDto;
import com.futuredyme.Dto.WorkProjectSeriesMetricDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesMetricService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workProjectSeries/metrics")
public class WorkProjectSeriesMetricController {



    private final WorkProjectSeriesMetricService workProjectSeriesMetricService;

    public WorkProjectSeriesMetricController(WorkProjectSeriesMetricService workProjectSeriesMetricService) {
        this.workProjectSeriesMetricService = workProjectSeriesMetricService;
    }

    @GetMapping("/heatMapTable/{buildMetricId}")
    public ResponseEntity<GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>>> getMetricListWithScheduleId(@PathVariable Long buildMetricId) {
        return ResponseEntity.ok(workProjectSeriesMetricService.getWorkProjectSeriesMetricTable(buildMetricId));
    }

    @PostMapping("/heatMapTable")
    public ResponseEntity<GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>>> getHeatMapTableWithWorkProjectSeriesIdList(@RequestBody List<UUID> workProjectSeriesIdList) {
        return ResponseEntity.ok(workProjectSeriesMetricService.getWorkProjectSeriesMetricTableWithWorkProjectSeriesIdList(workProjectSeriesIdList));
    }

}
