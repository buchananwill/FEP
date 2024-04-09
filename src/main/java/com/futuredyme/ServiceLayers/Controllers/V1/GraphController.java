package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeGraphService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import static com.futuredyme.ServiceLayers.Controllers.V1.PartyController.UPDATE_ACADEMIC;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/graphs")
@Profile(UPDATE_ACADEMIC)
public class GraphController {



    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final WorkTaskTypeBatchService workTaskTypeBatchService;

    private final WorkTaskTypeGraphService workTaskTypeGraphService;

    private final OrganizationsService organizationsService;

    public GraphController(WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeBatchService workTaskTypeBatchService, WorkTaskTypeGraphService workTaskTypeGraphService, OrganizationsService organizationsService) {

        this.workTaskTypeRepository = workTaskTypeRepository;
        this.workTaskTypeBatchService = workTaskTypeBatchService;
        this.workTaskTypeGraphService = workTaskTypeGraphService;
        this.organizationsService = organizationsService;
    }




    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypes(@RequestParam(value = "typeNameLike") String typeNameLike) {
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeGraphService.getWorkTaskTypeDtoGraphDtoByNameLike(typeNameLike);
        return ResponseEntity.ok(graphDto);
    }


}
