package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskTypeServiceV1;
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

    private final WorkTaskTypeServiceV1 workTaskTypeServiceV1;

    private final OrganizationsService organizationsService;

    public GraphController(WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeServiceV1 workTaskTypeServiceV1, OrganizationsService organizationsService) {

        this.workTaskTypeRepository = workTaskTypeRepository;
        this.workTaskTypeServiceV1 = workTaskTypeServiceV1;
        this.organizationsService = organizationsService;
    }




    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypes(@RequestParam(value = "typeNameLike") String typeNameLike) {
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeServiceV1.getWorkTaskTypeDtoGraphDto(typeNameLike);
        return ResponseEntity.ok(graphDto);
    }


}
