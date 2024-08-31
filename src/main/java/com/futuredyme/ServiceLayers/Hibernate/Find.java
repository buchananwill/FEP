package com.futuredyme.ServiceLayers.Hibernate;

import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.Query;
import org.hibernate.query.SelectionQuery;

import java.util.*;
import java.util.stream.Collectors;

public class Find {

    public static List<KnowledgeLevel> findKnowledgeLevelByKnowledgeLevelSeriesName(Session openSession, String knowledgeLevelSeries) {
        return openSession.createSelectionQuery("from KnowledgeLevel kl " +
                        "where kl.knowledgeLevelSeries.name = :name", KnowledgeLevel.class)
                .setParameter("name", knowledgeLevelSeries)
                .getResultList();
    }

    public static List<WorkProjectSeriesSchema> findWorkProjectSchemasByName(Session openSession, Set<String> workProjectSeriesNames) {

        RootGraph<WorkProjectSeriesSchema> cycleSchemaRootGraph = openSession.createEntityGraph(WorkProjectSeriesSchema.class, WorkProjectSeriesSchema.CAMEL_CASE);
        SelectionQuery<WorkProjectSeriesSchema> query = openSession.createSelectionQuery("from WorkProjectSeriesSchema wpss " +
                "where wpss.name in :workProjectSeriesNameSet", WorkProjectSeriesSchema.class);
        query.setParameter("workProjectSeriesNameSet", workProjectSeriesNames);
        query.setEntityGraph(cycleSchemaRootGraph, GraphSemantic.LOAD);
        return query.getResultList();


    }

    public static List<CycleSubspanGroup> findCycleSubspanGroupsByIds(Session openSession, Set<UUID> csgIds) {
        RootGraph<CycleSubspanGroup> entityGraph = openSession.createEntityGraph(CycleSubspanGroup.class, CycleSubspanGroup.CYCLE_SUBSPAN_GROUP);
        return openSession.createSelectionQuery("from CycleSubspanGroup csg " +
                "where csg.id in :cycleSubspanGroups", CycleSubspanGroup.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("cycleSubspanGroups", csgIds)
                .getResultList();
    }

    public static List<WorkProjectSeries> findServiceProductCyclesById(Session session, Set<UUID> workProjectSeriesIds) {
        RootGraph<WorkProjectSeries> entityGraph = session.createEntityGraph(WorkProjectSeries.class, WorkProjectSeries.GRAPH);
        return session.createSelectionQuery("from WorkProjectSeries spc " +
                "where spc.id in :idSet", WorkProjectSeries.class)
                .setParameter("idSet", workProjectSeriesIds)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static Map<UUID, List<DeliveryAllocation>> findDeliveryAllocationsByServiceProductCycleSchemaIds(Session session, Set<UUID> workProjectSeriesSchemaIds) {
        RootGraph<DeliveryAllocation> entityGraph = session.createEntityGraph(DeliveryAllocation.class, DeliveryAllocation.CAMEL_CASE);
        List<DeliveryAllocation> deliveryAllocationList = session.createSelectionQuery("from DeliveryAllocation sa " +
                        "join WorkProjectSeriesSchema spcs on sa.workProjectSeriesSchema.id = spcs.id " +
                        "where spcs.id in :idSet", DeliveryAllocation.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("idSet", workProjectSeriesSchemaIds)
                .getResultList();

        return deliveryAllocationList.stream().distinct().collect(Collectors.groupingBy(deliveryAllocation -> deliveryAllocation.getWorkProjectSeriesSchema().getId()));
    }

    public static List<CycleSubspanJoin> findCycleSubspanJoinsBySubspanId(Session session, Long cycleSubspanId) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinRootGraph = session.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY);
        return session.createSelectionQuery("from CycleSubspanJoin csj " +
                        "join CycleSubspan cs on cs.id = csj.cycleSubspan.id " +
                        "where cs.id = :id", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinRootGraph, GraphSemantic.LOAD)
                .setParameter("id", cycleSubspanId)
                .getResultList();
    }

    public static List<CycleSubspanJoin> findCycleSubspanJoinsByGroupIds(Session session, Set<UUID> cycleSubspanGroupIdSet) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinRootGraph = session.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY);
        return session.createSelectionQuery("from CycleSubspanJoin csj " +
                        "join CycleSubspanGroup csg on csg.id = csj.cycleSubspanGroup.id " +
                        "where csg.id in :idSet", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinRootGraph, GraphSemantic.LOAD)
                .setParameter("idSet", cycleSubspanGroupIdSet)
                .getResultList();
    }

    public static CycleSubspan findCycleSubspanById(Session session, long firstPeriod) {
        RootGraph<CycleSubspan> entityGraph = session.createEntityGraph(CycleSubspan.class, CycleSubspan.GRAPH);

        return session.createSelectionQuery("from CycleSubspan css " +
                        "where css.id = :id1", CycleSubspan.class)
                .setParameter("id1", firstPeriod)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .uniqueResult();
    }

    public static List<WorkTaskSeries> findServiceProductsFromCycleSubspanGroupAndScheduleId(Session session, CycleSubspanGroup firstCycleSubspanGroup, Long scheduleId) {
        RootGraph<WorkTaskSeries> entityGraph = session.createEntityGraph(WorkTaskSeries.class, WorkTaskSeries.SERVICE_PRODUCT_GRAPH);
        return session.createSelectionQuery("from WorkTaskSeries sp " +
                        "join CycleSubspanGroup csg on sp.cycleSubSpanGroup = csg " +
                        "join Schedule s on sp.workProjectSeries.schedule = s " +
                        "where csg = :group1 " +
                        "and s.id = :scheduleId", WorkTaskSeries.class)
                .setParameter("group1", firstCycleSubspanGroup)
                .setParameter("scheduleId", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<WorkTaskSeriesUnit> findServiceProductDeliveriesByServiceProductIds(Session session, Set<Long> workTaskSeriesIdSet) {
        RootGraph<WorkTaskSeriesUnit> entityGraph = session.createEntityGraph(WorkTaskSeriesUnit.class, WorkTaskSeriesUnit.WORK_TASK_SERIES_UNIT_GRAPH);
        return session.createSelectionQuery("from WorkTaskSeriesUnit spd " +
                        "join WorkTaskSeries sp on spd.workTaskSeries = sp " +
                        "where sp.id in :idSet", WorkTaskSeriesUnit.class)
                .setParameter("idSet", workTaskSeriesIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<WorkTaskSeriesUnit> findServiceProductDeliveriesByServiceProductCycleIdSet(Session session, Set<UUID> workProjectSeriesIdSet) {
        RootGraph<WorkTaskSeriesUnit> entityGraph = session.createEntityGraph(WorkTaskSeriesUnit.class, WorkTaskSeriesUnit.WORK_TASK_SERIES_UNIT_GRAPH);
        return session.createSelectionQuery("from WorkTaskSeriesUnit spd " +
                        "join WorkTaskSeries sp on spd.workTaskSeries = sp " +
                        "join WorkProjectSeries spc on sp.workProjectSeries = spc " +
                        "where spc.id in :idSet", WorkTaskSeriesUnit.class)
                .setParameter("idSet", workProjectSeriesIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<CarouselOrder> findCarouselOrdersFromUserRoleIds(Session session, Set<Long> idSet) {
        RootGraph<CarouselOrder> entityGraph = session.createEntityGraph(CarouselOrder.class, "graph.workProjectSeriesOrder");
        SelectionQuery<CarouselOrder> selectionQuery = session.createSelectionQuery("from CarouselOrder spco " +
                "inner join UserRole upr on upr = spco.userRole " +
                "where upr.id in :serviceUserIdSet", CarouselOrder.class);
        selectionQuery.setParameter("serviceUserIdSet", idSet);
        selectionQuery.setEntityGraph(entityGraph, GraphSemantic.LOAD);
        List<CarouselOrder> resultList = selectionQuery.getResultList();
        return resultList;
    }

    public static <T> T findUniquelyNamedEntityByName(Session session, String entityName, Class<T> requestedClass) {
        String queryString = "from " + requestedClass.getName() + " as entity where entity.name = :entityName";
        Query<T> query = session.createQuery(queryString, requestedClass);
        query.setParameter("entityName", entityName);
        return query.uniqueResult();
    }

    public static List<WorkTaskType> findAllWorkTaskTypes(Session session) {
        return session.createSelectionQuery("from WorkTaskType ", WorkTaskType.class)
                .getResultList();
    }


    public static List<KnowledgeDomain> findAllKnowledgeDomains(Session session) {
        return session.createSelectionQuery("from KnowledgeDomain ", KnowledgeDomain.class)
                .getResultList();
    }

    public static List<KnowledgeLevel> findAllKnowledgeLevels(Session session) {
        return session.createSelectionQuery("from KnowledgeLevel ", KnowledgeLevel.class)
                .getResultList();
    }

    public static AssetType getAssetType(Session session, String assetTypeName) {
        return session.createSelectionQuery("from AssetType at " +
                "where at.name = :assetTypeName", AssetType.class)
                .setParameter("assetTypeName", assetTypeName)
                .uniqueResult();
    }
}
