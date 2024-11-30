package com.futuredyme.Scheduling.Build.TasksWithBoxes;

import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Dto.ScheduleBom.WorkPlanData;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.Tasks.AssignmentResolver;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Supplier;

public class AssignmentForestGrower {

    private final PartyBoxCache partyBoxCache;
    @Getter
    private final TaskSourceBoxCache taskSourceBoxCache;
    private final AssignmentResolver<Supplier<Long>> assignmentResolver;
    private static final Logger logger = LoggerFactory.getLogger(AssignmentForestGrower.class);

    public AssignmentForestGrower(PartyBoxCache partyBoxCache, AssignmentResolver<Supplier<Long>> assignmentResolver) {
        this.partyBoxCache = partyBoxCache;
        this.assignmentResolver = assignmentResolver;
        taskSourceBoxCache = new MapTaskSourceBoxCache();
    }

    public void growForest(ScheduleBom scheduleBom) {
        WorkPlanData workPlanData = scheduleBom.getWorkPlanData();
        Map<Long, List<OrganizationWorkPlanDto>> parentToChildMap  = workPlanData.getParentToChildMap();

        List<DataNodeDto<OrganizationWorkPlanDto>> nodes = workPlanData.getOrganizationDtoGraphDto().nodes();
        // 1. Create boxes
        for (DataNodeDto<OrganizationWorkPlanDto> node : nodes) {
            partyBoxCache.getBox(node.data());
        }
        // 2. Join up hierarchy
        for (DataNodeDto<OrganizationWorkPlanDto> node : nodes) {
            List<OrganizationWorkPlanDto> organizationWorkPlanDtos = parentToChildMap.get(node.getId());
            for (OrganizationWorkPlanDto organizationWorkPlanDto : organizationWorkPlanDtos) {
                NoOverlapDomainBox parentBox = partyBoxCache.getBox(node.data());
                NoOverlapDomainBox childBox = partyBoxCache.getBox(organizationWorkPlanDto);
                parentBox.registerChild(childBox);
            }
        }
        // 3. Instantiated Task Sources
        for (DataNodeDto<OrganizationWorkPlanDto> node : nodes) {
            OrganizationWorkPlanDto data = node.data();
            if (data.workSchemaNodeId() != null) {
                NoOverlapDomainBox box = partyBoxCache.getBox(data);
                List<WorkSchemaNodeTaskSource> taskSources = assignmentResolver.apply(data::workSchemaNodeId);
                taskSources.forEach(ts -> ts.setBoxToConstrainCycle(box));
                taskSourceBoxCache.registerTaskSourceList(box, taskSources);
            }
        }


    }



}
