package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Controllers;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.Party.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.OrganizationDto;
import com.futuredyme.ServiceLayers.Database.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.PartyDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Transformers.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.*;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;
import java.util.function.Function;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/graphs")
@Profile("update-academic")
public class GraphController {

    private final OrganizationRepository organizationRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    public GraphController(OrganizationRepository organizationRepository, WorkTaskTypeRepository workTaskTypeRepository) {
        this.organizationRepository = organizationRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @GetMapping(value = "/organizations")
    @Transactional
    public ResponseEntity<GraphDto<ClosureNodeDto<Organization>>> getOrganizations() {
        Organization organization = organizationRepository.findByName("All Classes").orElseThrow(NoSuchElementException::new);
        Function<Organization, ClosureNodeDto<Organization>> dtoMapper = OrganizationDto::extract;
        GraphDtoBuilder<Organization, OrganizationRelationship> organizationGraphBuilder = new GraphDtoBuilder<>();
        return ResponseEntity.ok(organizationGraphBuilder.getGraphDto(organization, dtoMapper));
    }

    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<ClosureNodeDto<WorkTaskType>>> getWorkTaskTypes() {
        Optional<WorkTaskType> byId = workTaskTypeRepository.findById(17L);
        if (byId.isEmpty()) return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        Function<WorkTaskType, ClosureNodeDto<WorkTaskType>> dtoMapper = WorkTaskTypeDto::new;
        GraphDtoBuilder<WorkTaskType, WorkTaskTypeClosure> workTaskTypeGraphDtoBuilder = new GraphDtoBuilder<>();
        GraphDto<ClosureNodeDto<WorkTaskType>> graphDto = workTaskTypeGraphDtoBuilder.getGraphDto(byId.get(), dtoMapper);
        return ResponseEntity.ok(graphDto);
    }


}
