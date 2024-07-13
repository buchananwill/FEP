package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignmentRepository;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

@Component
public class OrganizationWorkAssignmentMapper implements WorkAssignmentMapper {

    private final WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository;

    public OrganizationWorkAssignmentMapper(WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository) {
        this.workProjectSeriesAssignmentRepository = workProjectSeriesAssignmentRepository;
    }

    @Override
    public void assignWork(TaskSourceBoxCache taskSourceBoxCache) {
        List<NoOverlapDomainBox> boxList = taskSourceBoxCache.getBoxList();
        for (NoOverlapDomainBox noOverlapDomainBox : boxList) {
            Organization owner = noOverlapDomainBox.getOwner();
            BiFunction<WorkProjectSeries, WorkSchemaNode, WorkProjectSeriesAssignment> assignmentMapper = (wps, wsn) -> new WorkProjectSeriesAssignment(wps, owner, wsn);
            Function<WorkSchemaNodeTaskSource, List<WorkProjectSeriesAssignment>> sourceMapper = source -> source.mapToAssignment(assignmentMapper);
            List<WorkSchemaNodeTaskSource> taskSourceList = taskSourceBoxCache.getTaskSourceList(noOverlapDomainBox);
            List<WorkProjectSeriesAssignment> list = taskSourceList.stream()
                    .map(sourceMapper)
                    .flatMap(List::stream)
                    .toList();
            workProjectSeriesAssignmentRepository.saveAllAndFlush(list);
        }
    }
}
