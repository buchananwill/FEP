package com.futuredyme.ServiceLayers.Hibernate;

import com.futuredyme.Entities.Calendar.Event;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Party.Person.PersonName;
import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Party.*;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.ServiceLayers.V1.Utils;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.Query;
import org.hibernate.query.SelectionQuery;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class Find {
    public static List<UserRole> findStudentRoles(Session openSession) {
        return openSession.createSelectionQuery("select upr from UserRole upr " +
                        "where upr.name = :name ", UserRole.class)
                .setParameter("name", PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME)
                .setEntityGraph(Utils.getUserPartyRoleGraph(openSession), GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<UserRole> findUserRolesByPartyIdSet(Session session, Set<Long> idSet) {
        RootGraph<UserRole> entityGraph = session.createEntityGraph(UserRole.class, UserRole.USER_PARTY_ROLE_GRAPH);
        return session.createSelectionQuery("select upr from UserRole upr " +
                "join Person p on p = upr.party " +
                "where p.id in :idSet", UserRole.class)
                .setParameter("idSet", idSet)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<PersonNameJoin> findPersonNameJoinsByNameValue(Session session, String nameValue) {
        RootGraph<PersonNameJoin> entityGraph = session.createEntityGraph(PersonNameJoin.class, "graph.personNameJoin");
        return session.createNamedQuery("PersonNameJoin.findByPersonName_ValueIgnoreCaseAndPerson_Id", PersonNameJoin.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("value", "%" + nameValue + "%")
                .setParameter("ordinalSet", Set.of(0,1))
                .getResultList();
    }

    public static List<KnowledgeLevel> findKnowledgeLevelByServiceCategoryName(Session openSession, String serviceCategory) {
        return openSession.createSelectionQuery("from KnowledgeLevel kl " +
                        "where kl.serviceCategory.name = :name", KnowledgeLevel.class)
                .setParameter("name", serviceCategory)
                .getResultList();
    }

    public static Map<KnowledgeLevel, Set<WorkTaskType>> findWorkTaskTypesByKnowledgeLevel(Session session, Set<KnowledgeLevel> knowledgeLevelSet) {
        RootGraph<WorkTaskType> productTypeRootGraph = session.createEntityGraph(WorkTaskType.class, WorkTaskType.CAMEL_CASE);
        SelectionQuery<WorkTaskType> selectionQuery = session.createSelectionQuery(
                "select spt from WorkTaskType spt " +
                        "where spt.knowledgeLevel in :knowledgeLevelSet ",
                WorkTaskType.class);

        selectionQuery
                .setParameter("knowledgeLevelSet", knowledgeLevelSet)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.LOAD);
        List<WorkTaskType> resultList = selectionQuery.getResultList();

        Map<KnowledgeLevel, Set<WorkTaskType>> responseSet = new HashMap<>();
        resultList.forEach(workTaskSeriesType -> {
            responseSet.computeIfAbsent(workTaskSeriesType.getKnowledgeLevel(), k -> new HashSet<>()).add(workTaskSeriesType);
        });

        return responseSet;

    }

    public static Map<WorkTaskType, Set<WorkProjectSeriesSchema>> findWorkProjectSchemasByWorkTaskType(Session openSession, Set<WorkTaskType> waskTaskSeriesTypeSet) {
        Map<WorkTaskType, Set<WorkProjectSeriesSchema>> productTypeSetMap = new HashMap<>();

        RootGraph<WorkProjectSeriesSchema> cycleSchemaRootGraph = openSession.createEntityGraph(WorkProjectSeriesSchema.class, WorkProjectSeriesSchema.CAMEL_CASE);
        Query<WorkProjectSeriesSchema> namedQuery = openSession.createNamedQuery(WorkProjectSeriesSchema.WORK_PROJECT_SERIES_SCHEMA_FIND_BY_SERVICE_PRODUCT_TYPE, WorkProjectSeriesSchema.class);
        namedQuery.setParameter("workTaskSeriesTypeSet", waskTaskSeriesTypeSet);
        namedQuery.setEntityGraph(cycleSchemaRootGraph, GraphSemantic.LOAD);
        namedQuery.getResultList()
                .forEach(workProjectSeriesSchema -> {
                    productTypeSetMap.computeIfAbsent(workProjectSeriesSchema.getWorkTaskType(), k -> new HashSet<>()).add(workProjectSeriesSchema);
                });

        return productTypeSetMap;
    }
    public static List<WorkProjectSeriesSchema> findWorkProjectSchemasByName(Session openSession, Set<String> workProjectSeriesNames) {

        RootGraph<WorkProjectSeriesSchema> cycleSchemaRootGraph = openSession.createEntityGraph(WorkProjectSeriesSchema.class, WorkProjectSeriesSchema.CAMEL_CASE);
        SelectionQuery<WorkProjectSeriesSchema> query = openSession.createSelectionQuery("from WorkProjectSeriesSchema wpss " +
                "where wpss.name in :workProjectSeriesNameSet", WorkProjectSeriesSchema.class);
        query.setParameter("workProjectSeriesNameSet", workProjectSeriesNames);
        query.setEntityGraph(cycleSchemaRootGraph, GraphSemantic.LOAD);
        return query.getResultList();


    }

    public static List<WorkProjectSeries> findServiceProductCyclesByScheduleId(Session session, Integer scheduleId) {
        RootGraph<WorkProjectSeries> entityGraph = session.createEntityGraph(WorkProjectSeries.class, WorkProjectSeries.GRAPH);

        return session.createSelectionQuery("from WorkProjectSeries spc " +
                        "join WorkTaskSeries sp on sp.workProjectSeries = spc " +
                        "join Schedule s on spc.schedule = s " +
                "where s.id = :id", WorkProjectSeries.class)
                .setParameter("id", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();

    }

    public static List<WorkTaskType> findServiceProductTypesByIdSet(Session session, Set<Long> workTaskSeriesTypeIdSet) {
        RootGraph<WorkTaskType> productTypeRootGraph = session.createEntityGraph(WorkTaskType.class, WorkTaskType.CAMEL_CASE);
        return session.createSelectionQuery("select spt from WorkTaskType spt " +
                "where spt.id in :idSet", WorkTaskType.class)
                .setParameter("idSet", workTaskSeriesTypeIdSet)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<ProviderRole> findPersonProvidersByKnowledgeDomainIdSet(Session session, Set<Long> knowledgeDomainIdSet) {
        RootGraph<ProviderRole> entityGraph = session.createEntityGraph(ProviderRole.class, "providerPartyRole.subgraph");
        return session.createSelectionQuery("select ppr from ProviderRole ppr " +
                "join KnowledgeDomain kd on ppr.knowledgeDomain = kd " +
                "inner join Person p on p = ppr.party " +
                "where kd.id in :idSet", ProviderRole.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("idSet", knowledgeDomainIdSet)
                .getResultList();
    }

    @NotNull
    public static List<CycleSubspanJoin> findAllCycleSubspanJoins(Session openSession) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinsGraph = openSession.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOINS_GRAPH);

        List<CycleSubspanJoin> fromCycleSubspanJoin = openSession
                .createSelectionQuery("from CycleSubspanJoin csj " +
                        "join fetch CycleSubspanGroup csg on csj.cycleSubspanGroup = csg " +
                        "join fetch CycleSubspan cs on csj.cycleSubspan = cs", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinsGraph, GraphSemantic.LOAD)
                .getResultList();

        Set<UUID> csgIds = fromCycleSubspanJoin.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());

        // Caching the CycleSubspanGroups, because Hibernate is a dumb-ass.
        findCycleSubspanGroupsByIds(openSession, csgIds);

        return fromCycleSubspanJoin;
    }

    public static List<CycleSubspanGroup> findCycleSubspanGroupsByIds(Session openSession, Set<UUID> csgIds) {
        RootGraph<CycleSubspanGroup> entityGraph = openSession.createEntityGraph(CycleSubspanGroup.class, CycleSubspanGroup.CYCLE_SUBSPAN_GROUP);
        return openSession.createSelectionQuery("from CycleSubspanGroup csg " +
                "where csg.id in :cycleSubspanGroups", CycleSubspanGroup.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("cycleSubspanGroups", csgIds)
                .getResultList();
    }

    public static List<WorkTaskSeriesUnit> findServiceProductDeliveriesByScheduleId(Session session, Long id) {
        RootGraph<WorkTaskSeriesUnit> entityGraph = session.createEntityGraph(WorkTaskSeriesUnit.class, WorkTaskSeriesUnit.WORK_TASK_SERIES_UNIT_GRAPH);
        return session.createSelectionQuery("from WorkTaskSeriesUnit spd " +
                "where spd.schedule.id = :id", WorkTaskSeriesUnit.class)
                .setParameter("id", id)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<WorkTaskSeries> findServiceProductsById(Session session, Set<Long> workTaskSeriesIds) {
        RootGraph<WorkTaskSeries> entityGraph = session.createEntityGraph(WorkTaskSeries.class, WorkTaskSeries.SERVICE_PRODUCT_GRAPH);
        return session.createSelectionQuery("from WorkTaskSeries sp " +
                "where sp.id in :idSet", WorkTaskSeries.class)
                .setParameter("idSet", workTaskSeriesIds)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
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

    public static void findCycleSubspanGroupsByJoinSet(Session session, Set<CycleSubspanJoin> cycleSubspanJoins) {
        List<CycleSubspanGroup> cycleSubspanGroupList = session.createSelectionQuery("from CycleSubspanGroup csg " +
                        "join CycleSubspanJoin csj on csj.cycleSubspanGroup = csg " +
                        "where csj in :csjSet", CycleSubspanGroup.class)
                .setParameter("csjSet", cycleSubspanJoins)
                .getResultList();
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

    public static List<QueueTreeNode> findQueueTreeNodesFromBuildMetricId(Session session, UUID buildMetricId) {
        RootGraph<QueueTreeNode> entityGraph = session.createEntityGraph(QueueTreeNode.class, QueueTreeNode.QUEUE_TREE_NODE_GRAPH);
        return session.createSelectionQuery("from QueueTreeNode qtn " +
                        "join BuildMetric bm on qtn.buildMetric = bm " +
                        "where bm.id = :id", QueueTreeNode.class)
                .setParameter("id", buildMetricId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<WorkProjectSeriesNodeLink> findNodeLinksByQueueTreeNodeIds(Session session, Set<UUID> qTreeNodeIdSet) {
        RootGraph<WorkProjectSeriesNodeLink> entityGraph = session.createEntityGraph(WorkProjectSeriesNodeLink.class, WorkProjectSeriesNodeLink.SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH);
        return session.createSelectionQuery("from WorkProjectSeriesNodeLink spcnl " +
                        "join QueueTreeNode qtn on spcnl.queueTreeNode = qtn " +
                        "where qtn.id in :idSet", WorkProjectSeriesNodeLink.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("idSet", qTreeNodeIdSet)
                .getResultList();
    }

    public static List<WorkProjectSeriesMetric> findServiceProductCycleMetricsByScheduleId(Integer scheduleId, Session session) {
        RootGraph<WorkProjectSeriesMetric> entityGraph = session.createEntityGraph(WorkProjectSeriesMetric.class, WorkProjectSeriesMetric.GRAPH);
        return session.createSelectionQuery("from WorkProjectSeriesMetric spcm " +
                        "join Schedule s on spcm.buildMetric.schedule = s " +
                        "where s.id = :id", WorkProjectSeriesMetric.class)
                .setParameter("id", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<CarouselOrderItem> findServiceProductOrderItemsFromUserRoleIds(Session session, Set<Long> userRoleIdSet) {
        RootGraph<CarouselOrderItem> entityGraph = session.createEntityGraph(CarouselOrderItem.class, "ServiceProductCycleOrderItem.Graph");
        List<CarouselOrderItem> idSet = session.createSelectionQuery("from CarouselOrderItem spcoi " +
                        "inner join CarouselOrder spco on spcoi.carouselOrder = spco " +
                        "where spco.userRole.id in :idSet", CarouselOrderItem.class)
                .setParameter("idSet", userRoleIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
        return idSet;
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

    public static List<CarouselOption> findCarouselOptionsByIdSet(Session session, Set<Long> carouselOptionIdSet) {
        return session.createNamedQuery("CarouselOption.findByIdSet", CarouselOption.class)
                .setParameter("idSet", carouselOptionIdSet)
                .getResultList();
    }

    public static List<CarouselOption> findCarouselOptionsByCarouselIdSet(Session session, Set<UUID> carouselIdSet) {
        RootGraph<CarouselOption> entityGraph = session.createEntityGraph(CarouselOption.class, CarouselOption.CAROUSEL_OPTION_GRAPH);
        return session.createNamedQuery(CarouselOption.CAROUSEL_OPTION_FIND_BY_CAROUSEL_ID_SET, CarouselOption.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("idSet", carouselIdSet)
                .getResultList();
    }

    public static List<WorkTaskSeriesUnitEnrollment> findServiceProductEnrollmentsByScheduleIdAndUserRoleId(Session session, Integer scheduleId, Integer studentId) {
        System.out.println("Student Id: " + studentId);
        System.out.println("Schedule Id: " + scheduleId);

        RootGraph<WorkTaskSeriesUnitEnrollment> entityGraph = session.createEntityGraph(WorkTaskSeriesUnitEnrollment.class, WorkTaskSeriesUnitEnrollment.WORK_TASK_SERIES_UNIT_GRAPH);
        return session.createNamedQuery(WorkTaskSeriesUnitEnrollment.FIND_BY_SCHEDULE_ID_AND_USER_ROLE_PARTY_ID, WorkTaskSeriesUnitEnrollment.class)
                .setParameter("scheduleId", scheduleId)
                .setParameter("userPartyRoleId", studentId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();

    }

    public static List<PersonNameJoin> findFirstAndLastNamesByPartyIds(Session session, Set<Long> integers) {
        RootGraph<PersonNameJoin> entityGraph = session.createEntityGraph(PersonNameJoin.class, PersonNameJoin.GRAPH);
        List<PersonNameJoin> personNameJoins = null;
        try {
            personNameJoins = session.createSelectionQuery("select p from PersonNameJoin p " +
                            "join Person per on per = p.person " +
                            "where per.id in :idSet " +
                            "and p.nameOrdinal in :nameOrdinalSet", PersonNameJoin.class)
                    .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                    .setParameter("idSet", integers)
                    .setParameter("nameOrdinalSet", Set.of(0, 1))
                    .getResultList();
        } catch (Exception e) {
            System.out.println(e.toString());
        }
        return personNameJoins;
    }

    public static List<CarouselGroup> findAllCarouselGroups(Session session) {
        RootGraph<CarouselGroup> entityGraph = session.createEntityGraph(CarouselGroup.class, CarouselGroup.GRAPH);
        return session.createSelectionQuery("from CarouselGroup", CarouselGroup.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<CarouselOrderItem> findCarouselOrderItemsByCarouselGroupId(Session session, String carouselGroupId) {
        RootGraph<CarouselOrderItem> entityGraph = session.createEntityGraph(CarouselOrderItem.class, CarouselOrderItem.CAROUSEL_ORDER_ITEM_GRAPH);
        return session.createSelectionQuery("from CarouselOrderItem coi " +
                "join CarouselOption co on co.id = coi.assignedCarouselOption.id " +
                "join Carousel c on c.id = co.carousel.id " +
                "join CarouselGroup cg on cg.id = c.carouselGroup.id " +
                "where cg.id = :carouselGroupId", CarouselOrderItem.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("carouselGroupId", UUID.fromString(carouselGroupId))
                .getResultList();
    }

    public static List<UserRole> findUserPartyRolesByIdSet(Session session, Set<Long> userPartyRoleIds) {
        RootGraph<UserRole> entityGraph = session.createEntityGraph(UserRole.class, UserRole.USER_PARTY_ROLE_GRAPH);
        return session.createSelectionQuery("from UserRole upr " +
                "where upr.id in :idSet", UserRole.class)
                .setParameter("idSet", userPartyRoleIds)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static <T> T findUniquelyNamedEntityByName(Session session, String entityName, Class<T> requestedClass) {
        String queryString = "from " + requestedClass.getName() + " as entity where entity.name = :entityName";
        Query<T> query = session.createQuery(queryString, requestedClass);
        query.setParameter("entityName", entityName);
        return query.uniqueResult();
    }

    public static List<WorkTask> findAllOpenWorkshopTasks(Session session) {
        return session.createSelectionQuery("from WorkTask wt ", WorkTask.class)
                .getResultList();
    }

    public static List<ProviderRoleTypeWorkTaskTypeSuitability> findServiceCompetenciesByServiceProductTypes(Session session, Set<WorkTaskType> workTaskTypes) {
        return session.createSelectionQuery("from ProviderRoleTypeWorkTaskTypeSuitability sc " +
                        "where sc.workTaskType in :workTaskSeriesTypes " +
                        "and sc.party.class != :partyProxy", ProviderRoleTypeWorkTaskTypeSuitability.class)
                .setParameter("workTaskSeriesTypes", workTaskTypes)
                .setParameter("partyProxy", PartyProxy.class)
                .getResultList();
    }

    public static List<WorkProjectSeriesSchema> findAllServiceProductSeriesSchemas(Session session) {
        RootGraph<WorkProjectSeriesSchema> entityGraph = session.createEntityGraph(WorkProjectSeriesSchema.class, WorkProjectSeriesSchema.CAMEL_CASE);
        return session.createSelectionQuery("from WorkProjectSeriesSchema ", WorkProjectSeriesSchema.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<Event> findAllScheduleEvents(Session session) {
        return session.createSelectionQuery("from Event ", Event.class)
                .getResultList();
    }

    public static List<Event> findEventsByPartyId(Session session, Integer partyId) {
        return session.createSelectionQuery("from Event e " +
                        "join EventAttendance ea on ea.event = e " +
                        "where ea.party.id = :partyId", Event.class)
                .setParameter("partyId", partyId)
                .getResultList();
    }

    public static List<ProviderRole> findProviderRolesByName(Session session, String name) {
        return session.createSelectionQuery("from ProviderRole pr " +
                "where pr.name = :name", ProviderRole.class)
                .setParameter("name", name)
                .getResultList();
    }

    public static List<WorkTaskType> findAllWorkTaskTypes(Session session) {
        return session.createSelectionQuery("from WorkTaskType ", WorkTaskType.class)
                .getResultList();
    }
    public static WorkTaskType findWorkTaskTypeByName(Session session, String name) {
        return session.createSelectionQuery("from WorkTaskType wtt " +
                        "where wtt.name = :name", WorkTaskType.class)
                .setParameter("name", name)
                .uniqueResult();
    }

    public static List<UserRole> findUserRolesByName(Session session, String userRoleName) {
        return session.createSelectionQuery("from UserRole ur " +
                "where ur.name = :name", UserRole.class)
                .setParameter("name", userRoleName)
                .getResultList();
    }

    public static List<ProviderRoleAvailability> findProviderAvailabilitiesFromProviderRoleSet(Session session, Set<ProviderRole> providerRoleSet) {
        return session.createSelectionQuery("from ProviderRoleAvailability pa " +
                        "where pa.providerRole in :providerRole", ProviderRoleAvailability.class)
                .setParameter("providerRole", providerRoleSet)
                .getResultList();
    }


    public static List<ProviderRoleAvailability> findProviderAvailabilitiesFromProviderRoleId(Session session, Integer providerRoleId) {
        return session.createSelectionQuery("from ProviderRoleAvailability pa " +
                        "where pa.providerRole.id = :id", ProviderRoleAvailability.class)
                .setParameter("id", providerRoleId)
                .getResultList();
    }

    public static List<CycleSubspan> findAllCycleSubspans(Session session, Long cycleId) {
        return session.createSelectionQuery("from CycleSubspan cs " +
                        "join Cycle c on cs.parentCycle = c " +
                        "where c.id = :cycleId", CycleSubspan.class)
                .setParameter("cycleId", cycleId)
                .getResultList();
    }

    public static List<ProviderRoleAvailability> findProviderAvailabilitiesFromProviderRoleIdSet(Session session, Set<Long> integers) {
        return session.createSelectionQuery("from ProviderRoleAvailability pr " +
                "where providerRole.id in :idSet", ProviderRoleAvailability.class)
                .setParameter("idSet", integers)
                .getResultList();
    }

    public static List<ProviderRole> findProviderRolesFromIdSet(Session session, Set<Long> integers) {
        return session.createSelectionQuery("from ProviderRole pr " +
                "where pr.id in :idSet", ProviderRole.class)
                .setParameter("idSet", integers)
                .getResultList();
    }

    public static List<CycleSubspan> findCycleSubspansByIdSet(Session session, Set<Long> cycleSubspanIdSet) {
        return session.createSelectionQuery("from CycleSubspan cs " +
                "where cs.id in :idSet", CycleSubspan.class)
                .setParameter("idSet", cycleSubspanIdSet)
                .getResultList();

    }

    public static List<ProviderRoleTypeWorkTaskTypeSuitability> findServiceCompetenciesByIdSet(Session session, Set<Long> idSet) {
        return session.createSelectionQuery("from ProviderRoleTypeWorkTaskTypeSuitability sc " +
                "where sc.id in :idSet", ProviderRoleTypeWorkTaskTypeSuitability.class)
                .setParameter("idSet", idSet)
                .getResultList();
    }

    public static Party findPartyById(Session session, Integer partyId) {
        return session.createSelectionQuery("from Party p " +
                "where p.id = :partyId", Party.class)
                .setParameter("partyId", partyId)
                .uniqueResult();
    }

    public static Person createNewPerson(Session session, String firstName, String lastName) {
        PersonName firstNameEntity = getPersonNameEntity(session, firstName);
        PersonName lastNameEntity = getPersonNameEntity(session, lastName);
        Person person = new Person(firstNameEntity, lastNameEntity);
        session.persist(person);
        return person;
    }

    private static PersonName getPersonNameEntity(Session session, String name) {
        PersonName personName = session.createSelectionQuery("from PersonName pn " +
                        "where pn.value = :value", PersonName.class)
                .setParameter("value", name)
                .uniqueResult();
        return personName == null ?  new PersonName(name) : personName;
    }

    public static KnowledgeDomain findKnowledgeDomainById(Session session, Long id) {
        int intExact = Math.toIntExact(id); // hack because TODO I'm going to move over to longs but haven't yet
        return session.createSelectionQuery("from KnowledgeDomain kd " +
                "where kd.id = :id", KnowledgeDomain.class)
                .setParameter("id", intExact)
                .uniqueResult();
    }

    public static WorkTask findWorkshopTaskById(Long id, Session session) {
        return session.createSelectionQuery("from WorkTask wt " +
                        "where wt.id = :id", WorkTask.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    public static Event findEventById(Session session, UUID id) {
        return session.createSelectionQuery("from Event e " +
                "where e.id = :id", Event.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    public static List<WorkSeriesBundleAssignment> workSeriesBundleDeliveries(Session session) {
        return session.createSelectionQuery("from WorkSeriesBundleAssignment ", WorkSeriesBundleAssignment.class)
                .getResultList();
    }

    public static List<Organization> organizationsById(Session openSession, Set<Long> longs) {
        return openSession.createSelectionQuery("from Organization o " +
                "where o.id in :longSet", Organization.class)
                .setParameter("longSet", longs)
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
