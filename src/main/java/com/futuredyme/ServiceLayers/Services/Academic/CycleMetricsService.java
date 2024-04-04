package com.futuredyme.ServiceLayers.Services.Academic;


import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.BuildTimetableFromDatabase;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Time.CycleSubspanJoin;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.ServiceLayers.Dto.Bespoke.*;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.QueueTreeNodeDto;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Dto.Generic.Utility.NameIdStringTuple;
import com.futuredyme.ServiceLayers.Dto.Generic.Utility.NamedNumberRecord;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CycleMetricsService {

    private final SessionFactory sessionFactory;

    private final ApplicationContext applicationContext;

    public CycleMetricsService(SessionFactory sessionFactory, ApplicationContext applicationContext) {
        this.sessionFactory = sessionFactory;
        this.applicationContext = applicationContext;
    }


    public BuildMetricDto getBuildMetricDto(Long scheduleId) {
        BuildMetricDto buildMetricDto = null;
        try (Session session = sessionFactory.openSession()) {
            BuildMetric buildMetric = session.createSelectionQuery("from BuildMetric bm " +
                            "join Schedule s on s = bm.schedule " +
                            "where s.id = :id", BuildMetric.class)
                    .setParameter("id", scheduleId)
                    .uniqueResult();

            List<QueueTreeNode> queueTreeNodeList = Find.findQueueTreeNodesFromBuildMetricId(session, buildMetric.getId());

            Set<UUID> qTreeNodeIdSet = queueTreeNodeList.stream().map(QueueTreeNode::getId).collect(Collectors.toSet());

            List<WorkProjectSeriesNodeLink> nodeLinksByQueueTreeNodeIds = Find.findNodeLinksByQueueTreeNodeIds(session, qTreeNodeIdSet);

            Set<UUID> serviceProductSeriesIdSet = nodeLinksByQueueTreeNodeIds.stream().map(WorkProjectSeriesNodeLink::getWorkProjectSeries).map(WorkProjectSeries::getId).collect(Collectors.toSet());

            List<WorkProjectSeries> workProjectSeriessById = Find.findServiceProductCyclesById(session, serviceProductSeriesIdSet);

            Map<QueueTreeNode, List<WorkProjectSeriesNodeLink>> queueTreeNodeListMap = nodeLinksByQueueTreeNodeIds.stream().collect(Collectors.groupingBy(WorkProjectSeriesNodeLink::getQueueTreeNode));


            List<QueueTreeNodeDto> queueTreeNodeDtoList = queueTreeNodeListMap.entrySet().stream().sorted(Comparator.comparing(entry -> entry.getKey().getNodeNumber())).map(QueueTreeNodeDto::extractQtreeNodeDto).toList();
            buildMetricDto = new BuildMetricDto(
                    buildMetric.getId(),
                    buildMetric.getFinalState().toString(),
                    buildMetric.getTotalAllocationLoops(),
                    scheduleId,
                    queueTreeNodeDtoList
            );

        }
        return buildMetricDto;
    }


    public AllSubjectsContactTimeDTO getAllSubjectsContactTimeDTO() {
        AllSubjectsContactTimeDTO responseObject = null;



        BuildTimetableFromDatabase preSchedulingAnalysis = applicationContext.getBean(BuildTimetableFromDatabase.class);
            responseObject = preSchedulingAnalysis.getFullSchoolSummary();

        return responseObject;
    }

    public NamedNumberRecord getSingleServiceProductCategoryContactTimeBreakdown(String serviceProductCategoryName) {
        NamedNumberRecord responseObject = null;


        BuildTimetableFromDatabase buildTimetableFromDatabase = applicationContext.getBean(BuildTimetableFromDatabase.class);
        responseObject = buildTimetableFromDatabase.getSingleSubjectByYearGroupBreakdown(serviceProductCategoryName);

        return responseObject;
    }

    public List<NamedNumberRecord> getAllServiceProductCategoryContactTimeBreakdowns() {
        List<NamedNumberRecord> responseObject = new ArrayList<>();

        BuildTimetableFromDatabase preSchedulingAnalysis = applicationContext.getBean(BuildTimetableFromDatabase.class);



        responseObject = preSchedulingAnalysis.getAllYearGroupBreakdowns();

        return responseObject ;
    }

    public List<NameIdStringTuple> getListOfLessonCycleMetricsWithInfinityCosts(Integer scheduleId) {
        List<NameIdStringTuple> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {

            List<WorkProjectSeriesMetric> serviceProductSeriesMetrics = Find.findServiceProductCycleMetricsByScheduleId(scheduleId, session);
            Map<WorkProjectSeries, List<WorkProjectSeriesMetric>> filteredCycleMetricsByServiceProductCycleId = serviceProductSeriesMetrics.stream()
                    .collect(Collectors.groupingBy(
                            WorkProjectSeriesMetric::getWorkProjectSeries)
                    )
                    .entrySet().stream()
                    .filter(uuidListEntry -> uuidListEntry.getValue().stream()
                            .anyMatch(serviceProductSeriesMetric -> serviceProductSeriesMetric.getInfinityCostCount() > 0)
                    )
                    .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    Map.Entry::getValue
                            )
                    );
            filteredCycleMetricsByServiceProductCycleId.entrySet().stream().sorted(Comparator.comparingInt(entry -> entry.getValue().stream().mapToInt(sPCM -> (sPCM.getFiniteCostCount()-sPCM.getInfinityCostCount())).sum())).map(Map.Entry::getKey).map(key -> new NameIdStringTuple(key.getServiceProductCycleSchema().getName(), key.getId().toString())).forEach(responseList::add);
        }
        return responseList;
    }

    public LessonCycleMetricSummaryDTO getLessonCycleBuildMetricSummary(String lessonCycleId) {
        LessonCycleMetricSummaryDTO lessonCycleMetricSummaryDTO = null;

        try (Session session = sessionFactory.openSession()) {
            RootGraph<WorkProjectSeriesMetric> entityGraph = session.createEntityGraph(WorkProjectSeriesMetric.class, WorkProjectSeriesMetric.GRAPH);
            List<WorkProjectSeriesMetric> serviceProductSeriesMetrics = session.createSelectionQuery("from WorkProjectSeriesMetric spcm " +
                            "join WorkProjectSeries spc on spcm.workProjectSeries = spc " +
                            "where spc.id = :id", WorkProjectSeriesMetric.class)
                    .setParameter("id", UUID.fromString(lessonCycleId))
                    .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                    .getResultList();
            Set<Long> cycleSubspanGroupIdSet = serviceProductSeriesMetrics.stream().map(WorkProjectSeriesMetric::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());
            List<CycleSubspanJoin> cycleSubspanJoinsByGroupIds = Find.findCycleSubspanJoinsByGroupIds(session, cycleSubspanGroupIdSet);
            Map<CycleSubspanGroup, List<CycleSubspan>> cycleSubspanGroupListMap = new HashMap<>();
            cycleSubspanJoinsByGroupIds.stream().distinct().forEach(cycleSubspanJoin -> {
                cycleSubspanGroupListMap.computeIfAbsent(cycleSubspanJoin.getCycleSubspanGroup(), k -> new ArrayList<>()).add(cycleSubspanJoin.getCycleSubspan());
            });
            LessonCycleMetricDTO.Convertor convertor = new LessonCycleMetricDTO.Convertor(cycleSubspanGroupListMap);
            List<LessonCycleMetricDTO> lessonCycleMetricDTOList = serviceProductSeriesMetrics.stream().map(convertor::convert).toList();
            String lessonCycleSchemaName = serviceProductSeriesMetrics.get(0).getWorkProjectSeries().getServiceProductCycleSchema().getName();
            lessonCycleMetricSummaryDTO = new LessonCycleMetricSummaryDTO(
                    lessonCycleId,
                    lessonCycleMetricDTOList,
                    lessonCycleSchemaName
            );
        } catch (Exception e) {
            if (lessonCycleMetricSummaryDTO == null) System.out.println("WTF, mate?");
        }
        return lessonCycleMetricSummaryDTO;
    }
}
