package com.futuredyme.ServiceLayers.V2.Services.ScheduleBom;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Dto.ScheduleBom.WorkPlanData;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOption;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkPlanDataService {

    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;
    private final ParallelWpsNeededForCarouselOptionRepository parallelWpsNeededForCarouselOptionRepository;
    private final OrganizationGraphService organizationGraphService;

    public WorkPlanDataService(WorkSchemaNodeGraphService workSchemaNodeGraphService, ParallelWpsNeededForCarouselOptionRepository parallelWpsNeededForCarouselOptionRepository, OrganizationGraphService organizationGraphService) {
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.parallelWpsNeededForCarouselOptionRepository = parallelWpsNeededForCarouselOptionRepository;
        this.organizationGraphService = organizationGraphService;
    }

    public WorkPlanData getWorkPlanData() {
        Map<Long, GenericNestedDto<WorkSchemaNodeDto>> genericNestedDtoMap = workSchemaNodeGraphService.getNestedEntityTreeList().stream()
                .collect(Collectors.toMap(
                        dto -> dto.data().getId(),
                        Function.identity()
                ));
        Map<Long, ParallelWpsNeededForCarouselOptionDto> carouselOptionDtoMap = MappingFunctions.mapIdsToEntities(parallelWpsNeededForCarouselOptionRepository.findAll().stream().map(ParallelWpsNeededForCarouselOption::convertToDto).collect(Collectors.toList()));
        GraphDto<OrganizationWorkPlanDto> organizationsWithWorkAssignments = organizationGraphService.findOrganizationsWithWorkAssignments();

        return new WorkPlanData(organizationsWithWorkAssignments, carouselOptionDtoMap, genericNestedDtoMap);
    }
}
