package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.Services.Generic.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Function;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/graphs")
@Profile(UPDATE_ACADEMIC)
public class GraphController {



    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final OrganizationsService organizationsService;

    public GraphController(WorkTaskTypeRepository workTaskTypeRepository, OrganizationsService organizationsService) {

        this.workTaskTypeRepository = workTaskTypeRepository;
        this.organizationsService = organizationsService;
    }




    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypes() {
        List<WorkTaskType> teachingLessonTypes = workTaskTypeRepository.findByNameLikeIgnoreCase("Teaching%")
                .stream()
                .filter(wtt -> !wtt.getClosuresAsParent().stream()
                        .map(WorkTaskTypeClosure::getChild)
                        .map(WorkTaskType::getWorkProjectSeriesSchemas)
                        .flatMap(Collection::stream)
                        .toList().isEmpty())
                .toList();


        Function<WorkTaskType, WorkTaskTypeDto> dtoMapper = WorkTaskType::convertToDto;
        GraphDtoBuilder<WorkTaskType, WorkTaskTypeClosure, WorkTaskTypeDto> workTaskTypeGraphDtoBuilder = new GraphDtoBuilder<>();
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeGraphDtoBuilder.getGraphDto(teachingLessonTypes);
        return ResponseEntity.ok(graphDto);
    }


}
