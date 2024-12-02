package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesAssignmentRepository;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

@Component
public class OrganizationWorkAssignmentMapper implements WorkAssignmentMapper {

    private static final Logger log = LoggerFactory.getLogger(OrganizationWorkAssignmentMapper.class);
    private final WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository;

    public OrganizationWorkAssignmentMapper(WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository) {
        this.workProjectSeriesAssignmentRepository = workProjectSeriesAssignmentRepository;
    }

    /**
     * TODO: Re-implement after the new scheduling algorithm is finished.
     * */
    @Override
    public void assignWork(TaskSourceBoxCache taskSourceBoxCache, PartyBoxCache partyBoxCache) {
        /*
        List<NoOverlapDomainBox> boxList = taskSourceBoxCache.getBoxList();
        List<WorkProjectSeriesAssignment> masterList = new ArrayList<>();
        for (NoOverlapDomainBox noOverlapDomainBox : boxList) {
            Organization owner = partyBoxCache.getOwner(noOverlapDomainBox);
            BiFunction<WorkProjectSeries, WorkSchemaNode, WorkProjectSeriesAssignment> assignmentMapper = (wps, wsn) -> new WorkProjectSeriesAssignment(wps, owner, wsn);
            Function<WorkSchemaNodeTaskSource, List<WorkProjectSeriesAssignment>> sourceMapper = source -> source.mapToAssignment(assignmentMapper);
            List<WorkSchemaNodeTaskSource> taskSourceList = taskSourceBoxCache.getTaskSourceList(noOverlapDomainBox);
            log.info("About to map assignments.");
            List<WorkProjectSeriesAssignment> list = taskSourceList.stream()
                    .map(sourceMapper)
                    .flatMap(List::stream)
                    .toList();
            log.info("Adding assignments to list.");
            masterList.addAll(list);
        }

        // Step 2: Process in batches
        int batchSize = 100;
        for (int i = 0; i < masterList.size(); i += batchSize) {
            log.info("Processing batch number {}.", i);
            int end = Math.min(masterList.size(), i + batchSize);
            List<WorkProjectSeriesAssignment> batch = masterList.subList(i, end);
            workProjectSeriesAssignmentRepository.saveAll(batch);
        }
        workProjectSeriesAssignmentRepository.flush();

         */
    }
}
