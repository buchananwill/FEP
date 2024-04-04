package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.Graph.GraphDto;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import com.futuredyme.ServiceLayers.Services.Generic.WorkTaskTypeService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/graphs")
@Profile(UPDATE_ACADEMIC)
public class GraphController {



    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final WorkTaskTypeService workTaskTypeService;

    private final OrganizationsService organizationsService;

    public GraphController(WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeService workTaskTypeService, OrganizationsService organizationsService) {

        this.workTaskTypeRepository = workTaskTypeRepository;
        this.workTaskTypeService = workTaskTypeService;
        this.organizationsService = organizationsService;
    }




    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypes(@RequestParam(value = "typeNameLike") String typeNameLike) {
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeService.getWorkTaskTypeDtoGraphDto(typeNameLike);
        return ResponseEntity.ok(graphDto);
    }


}
