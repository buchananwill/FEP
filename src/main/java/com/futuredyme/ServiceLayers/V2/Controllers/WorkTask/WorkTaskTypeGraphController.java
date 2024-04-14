package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForGraphs;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeGraphService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/workTaskTypes")
public class WorkTaskTypeGraphController extends AbstractCrudControllerForGraphs<WorkTaskType, WorkTaskTypeDto, WorkTaskTypeClosure> {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeGraphController.class);
    private final WorkTaskTypeGraphService workTaskTypeGraphService;

    public WorkTaskTypeGraphController(WorkTaskTypeGraphService workTaskTypeGraphService) {
        this.workTaskTypeGraphService = workTaskTypeGraphService;
    }

    @Override
    protected GraphService<WorkTaskType, WorkTaskTypeDto, WorkTaskTypeClosure> getGraphService() {
        return workTaskTypeGraphService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }


    @GetMapping(value = "/graphs/byName")
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getGraph(@RequestParam(value = "typeNameLike", required = true) String typeNameLike) {
        return processWithDefaultExceptionHandling(
                () -> {
                    if (typeNameLike == null) {
                        return super.getGraph();
                    }

                    GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeGraphService.getWorkTaskTypeDtoGraphDtoByNameLike(typeNameLike);
                    return ResponseEntity.ok(graphDto);
                },
                getLogger()
        );
    }
}
