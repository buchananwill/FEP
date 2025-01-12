package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Metrics.BuildMetricExtractorWithScheduleContext;
import com.futuredyme.Entities.Metrics.IdToEntitiesMapper;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.ServiceLayers.Repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuildMetricPostProcessor {

    private final ScheduleRepository scheduleRepository;
    private final TaskSourceEntityRepository taskSourceEntityRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;
    private final QueueTreeNodeRepository queueTreeNodeRepository;
    private final BuildMetricRepository buildMetricRepository;

    public BuildMetricPostProcessor(ScheduleRepository scheduleRepository,
                                    TaskSourceEntityRepository taskSourceEntityRepository, OrganizationRepository organizationRepository, WorkSchemaNodeRepository workSchemaNodeRepository, CycleSubspanGroupRepository cycleSubspanGroupRepository, QueueTreeNodeRepository queueTreeNodeRepository, BuildMetricRepository buildMetricRepository) {
        this.scheduleRepository = scheduleRepository;
        this.taskSourceEntityRepository = taskSourceEntityRepository;
        this.organizationRepository = organizationRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.queueTreeNodeRepository = queueTreeNodeRepository;
        this.buildMetricRepository = buildMetricRepository;
    }

    @Transactional
    public void saveBuildMetrics(SchedulingContext schedulingContext, ScheduleDto scheduleDto) {
        if (!schedulingContext.succeeded() || scheduleDto.autoBuildParameters().forceSaveMetrics()) {
            BuildMetricExtractorWithScheduleContext buildMetricExtractor = schedulingContext.getBuildMetricExtractor();
            Schedule schedule = scheduleRepository.findById(scheduleDto.getId()).orElseThrow();
            buildMetricExtractor.getBuildMetric(schedule, new IdToEntitiesMapper() {
                        @Override
                        public Organization getOrganization(Long id) {
                            return organizationRepository.findById(id).orElseThrow();

                        }

                        @Override
                        public WorkSchemaNode getWorkSchemaNode(Long id) {
                            return workSchemaNodeRepository.findById(id).orElseThrow();
                        }

                        @Override
                        public CycleSubspanGroup getCycleSubspanGroup(Long id) {
                            return cycleSubspanGroupRepository.findById(id).orElseThrow();
                        }
                    },
                    taskSourceEntityRepository::saveAllAndFlush,
                    queueTreeNodeRepository::saveAllAndFlush,
                    buildMetricRepository::saveAndFlush
            );

        }
    }

}
