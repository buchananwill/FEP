package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;


import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.DomainData.EducationScheduling.School.BuildTimetableFromDatabase;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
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

            List<QueueTreeNode> queueTreeNodeList = HibernateQuery.findQueueTreeNodesFromBuildMetricId(session, buildMetric.getId());

            Set<UUID> qTreeNodeIdSet = queueTreeNodeList.stream().map(QueueTreeNode::getId).collect(Collectors.toSet());

            List<ServiceProductCycleNodeLink> nodeLinksByQueueTreeNodeIds = HibernateQuery.findNodeLinksByQueueTreeNodeIds(session, qTreeNodeIdSet);

            Set<UUID> serviceProductSeriesIdSet = nodeLinksByQueueTreeNodeIds.stream().map(ServiceProductCycleNodeLink::getServiceProductCycle).map(ServiceProductSeries::getId).collect(Collectors.toSet());

            List<ServiceProductSeries> serviceProductSeriessById = HibernateQuery.findServiceProductCyclesById(session, serviceProductSeriesIdSet);

            Map<QueueTreeNode, List<ServiceProductCycleNodeLink>> queueTreeNodeListMap = nodeLinksByQueueTreeNodeIds.stream().collect(Collectors.groupingBy(ServiceProductCycleNodeLink::getQueueTreeNode));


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

            List<ServiceProductCycleMetric> serviceProductSeriesMetrics = HibernateQuery.findServiceProductCycleMetricsByScheduleId(scheduleId, session);
            Map<ServiceProductSeries, List<ServiceProductCycleMetric>> filteredCycleMetricsByServiceProductCycleId = serviceProductSeriesMetrics.stream()
                    .collect(Collectors.groupingBy(
                            ServiceProductCycleMetric::getServiceProductCycle)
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
            RootGraph<ServiceProductCycleMetric> entityGraph = session.createEntityGraph(ServiceProductCycleMetric.class, ServiceProductCycleMetric.GRAPH);
            List<ServiceProductCycleMetric> serviceProductSeriesMetrics = session.createSelectionQuery("from ServiceProductCycleMetric spcm " +
                            "join ServiceProductSeries spc on spcm.serviceProductSeries = spc " +
                            "where spc.id = :id", ServiceProductCycleMetric.class)
                    .setParameter("id", UUID.fromString(lessonCycleId))
                    .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                    .getResultList();
            Set<Integer> cycleSubspanGroupIdSet = serviceProductSeriesMetrics.stream().map(ServiceProductCycleMetric::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());
            List<CycleSubspanJoin> cycleSubspanJoinsByGroupIds = HibernateQuery.findCycleSubspanJoinsByGroupIds(session, cycleSubspanGroupIdSet);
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
