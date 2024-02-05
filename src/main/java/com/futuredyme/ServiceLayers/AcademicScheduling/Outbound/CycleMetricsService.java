package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound;


import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.DomainData.EducationScheduling.School.BuildTimetableFromDatabase;
import com.futuredyme.Generic.Data.Models.CycleSubspan;
import com.futuredyme.Generic.Data.Models.CycleSubspanGroup;
import com.futuredyme.Generic.Data.Models.CycleSubspanJoin;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.*;
import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateFind;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CycleMetricsService {

    private final SessionFactory sessionFactory;

    public CycleMetricsService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }


    public BuildMetricDto getBuildMetricDto(Integer scheduleId) {
        BuildMetricDto buildMetricDto = null;
        try (Session session = sessionFactory.openSession()) {
            BuildMetric buildMetric = session.createSelectionQuery("from BuildMetric bm " +
                            "join Schedule s on s = bm.schedule " +
                            "where s.id = :id", BuildMetric.class)
                    .setParameter("id", scheduleId)
                    .uniqueResult();

            List<QueueTreeNode> queueTreeNodeList = HibernateFind.findQueueTreeNodesFromBuildMetricId(session, buildMetric.getId());

            Set<UUID> qTreeNodeIdSet = queueTreeNodeList.stream().map(QueueTreeNode::getId).collect(Collectors.toSet());

            List<WorkProjectSeriesNodeLink> nodeLinksByQueueTreeNodeIds = HibernateFind.findNodeLinksByQueueTreeNodeIds(session, qTreeNodeIdSet);

            Set<UUID> serviceProductSeriesIdSet = nodeLinksByQueueTreeNodeIds.stream().map(WorkProjectSeriesNodeLink::getServiceProductCycle).map(WorkProjectSeries::getId).collect(Collectors.toSet());

            List<WorkProjectSeries> workProjectSeriessById = HibernateFind.findServiceProductCyclesById(session, serviceProductSeriesIdSet);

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


            BuildTimetableFromDatabase preSchedulingAnalysis = new BuildTimetableFromDatabase(sessionFactory);
            responseObject = preSchedulingAnalysis.getFullSchoolSummary();

        return responseObject;
    }

    public NamedNumberRecord getSingleServiceProductCategoryContactTimeBreakdown(String serviceProductCategoryName) {
        NamedNumberRecord responseObject = null;

        BuildTimetableFromDatabase buildTimetableFromDatabase = new BuildTimetableFromDatabase(sessionFactory);
        responseObject = buildTimetableFromDatabase.getSingleSubjectByYearGroupBreakdown(serviceProductCategoryName);

        return responseObject;
    }

    public List<NamedNumberRecord> getAllServiceProductCategoryContactTimeBreakdowns() {
        List<NamedNumberRecord> responseObject = new ArrayList<>();

        BuildTimetableFromDatabase preSchedulingAnalysis = new BuildTimetableFromDatabase(sessionFactory);



        responseObject = preSchedulingAnalysis.getAllYearGroupBreakdowns();

        return responseObject ;
    }

    public List<NameIdStringTuple> getListOfLessonCycleMetricsWithInfinityCosts(Integer scheduleId) {
        List<NameIdStringTuple> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {

            List<WorkProjectSeriesMetric> serviceProductSeriesMetrics = HibernateFind.findServiceProductCycleMetricsByScheduleId(scheduleId, session);
            Map<WorkProjectSeries, List<WorkProjectSeriesMetric>> filteredCycleMetricsByServiceProductCycleId = serviceProductSeriesMetrics.stream()
                    .collect(Collectors.groupingBy(
                            WorkProjectSeriesMetric::getServiceProductCycle)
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
                            "join WorkProjectSeries spc on spcm.serviceProductSeries = spc " +
                            "where spc.id = :id", WorkProjectSeriesMetric.class)
                    .setParameter("id", UUID.fromString(lessonCycleId))
                    .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                    .getResultList();
            Set<Integer> cycleSubspanGroupIdSet = serviceProductSeriesMetrics.stream().map(WorkProjectSeriesMetric::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());
            List<CycleSubspanJoin> cycleSubspanJoinsByGroupIds = HibernateFind.findCycleSubspanJoinsByGroupIds(session, cycleSubspanGroupIdSet);
            Map<CycleSubspanGroup, List<CycleSubspan>> cycleSubspanGroupListMap = new HashMap<>();
            cycleSubspanJoinsByGroupIds.stream().distinct().forEach(cycleSubspanJoin -> {
                cycleSubspanGroupListMap.computeIfAbsent(cycleSubspanJoin.getCycleSubspanGroup(), k -> new ArrayList<>()).add(cycleSubspanJoin.getCycleSubspan());
            });
            LessonCycleMetricDTO.Convertor convertor = new LessonCycleMetricDTO.Convertor(cycleSubspanGroupListMap);
            List<LessonCycleMetricDTO> lessonCycleMetricDTOList = serviceProductSeriesMetrics.stream().map(convertor::convert).toList();
            String lessonCycleSchemaName = serviceProductSeriesMetrics.get(0).getServiceProductCycle().getServiceProductCycleSchema().getName();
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
