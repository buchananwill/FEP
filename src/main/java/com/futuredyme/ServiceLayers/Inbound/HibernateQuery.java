package com.futuredyme.ServiceLayers.Inbound;

import com.futuredyme.GenericData.Calendar.Event;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import com.futuredyme.GenericData.CarouselScheduling.CarouselGroup;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOption;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.GenericData.PhysicalEntities.Party.*;
import com.futuredyme.GenericData.PhysicalEntities.Roles.*;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrder;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProduct;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductDelivery;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductEnrollment;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.Query;
import org.hibernate.query.SelectionQuery;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class HibernateQuery {
    public static List<UserRole> findStudentRoles(Session openSession) {
        return openSession.createSelectionQuery("select upr from UserRole upr " +
                        "where upr.name = :name ", UserRole.class)
                .setParameter("name", PartyTypes.STUDENT_USER_ROLE_NAME)
                .setEntityGraph(Utils.getUserPartyRoleGraph(openSession), GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<UserRole> findUserRolesByPartyIdSet(Session session, Set<Integer> idSet) {
        RootGraph<UserRole> entityGraph = session.createEntityGraph(UserRole.class, UserRole.USER_PARTY_ROLE);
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

    public static Map<KnowledgeLevel, Set<ServiceProductType>> findServiceProductTypesByKnowledgeLevel(Session openSession, Set<KnowledgeLevel> knowledgeLevelSet) {
        RootGraph<ServiceProductType> productTypeRootGraph = openSession.createEntityGraph(ServiceProductType.class, ServiceProductType.SERVICE_PRODUCT_TYPE);
        SelectionQuery<ServiceProductType> selectionQuery = openSession.createSelectionQuery(
                "select spt from ServiceProductType spt " +
                        "where spt.knowledgeLevel in :knowledgeLevelSet ",
                ServiceProductType.class);

        selectionQuery
                .setParameter("knowledgeLevelSet", knowledgeLevelSet)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.LOAD);
        List<ServiceProductType> resultList = selectionQuery.getResultList();

        Map<KnowledgeLevel, Set<ServiceProductType>> responseSet = new HashMap<>();
        resultList.forEach(serviceProductType -> {
            responseSet.computeIfAbsent(serviceProductType.getKnowledgeLevel(), k -> new HashSet<>()).add(serviceProductType);
        });

        return responseSet;

    }

    public static Map<ServiceProductType, Set<ServiceProductSeriesSchema>> findServiceProductSchemasByServiceProductType(Session openSession, Set<ServiceProductType> subjectProductTypeSet) {
        Map<ServiceProductType, Set<ServiceProductSeriesSchema>> productTypeSetMap = new HashMap<>();

        RootGraph<ServiceProductSeriesSchema> cycleSchemaRootGraph = openSession.createEntityGraph(ServiceProductSeriesSchema.class, ServiceProductSeriesSchema.GRAPH);
        Query<ServiceProductSeriesSchema> namedQuery = openSession.createNamedQuery("ServiceProductCycleSchema.findByServiceProductType", ServiceProductSeriesSchema.class);
        namedQuery.setParameter("serviceProductTypeSet", subjectProductTypeSet);
        namedQuery.setEntityGraph(cycleSchemaRootGraph, GraphSemantic.LOAD);
        namedQuery.getResultList()
                .forEach(serviceProductSeriesSchema -> {
                    productTypeSetMap.computeIfAbsent(serviceProductSeriesSchema.getServiceProductType(), k -> new HashSet<>()).add(serviceProductSeriesSchema);
                });

        return productTypeSetMap;
    }

    public static Set<ServiceRequirement> findServiceRequirements(Session openSession, Set<UserRole> userRoles, Set<KnowledgeLevel> knowledgeLevelSet) {
        return openSession.createSelectionQuery("select sr from ServiceRequirement sr " +
                "where sr.userRole in :userPartyRoles " +
                "and sr.knowledgeLevel in :knowledgeLevelSet", ServiceRequirement.class)
                .setParameter("userPartyRoles", userRoles)
                .setParameter("knowledgeLevelSet", knowledgeLevelSet)
                .getResultStream().collect(Collectors.toSet());
    }

    public static Set<ServiceRequirement> findServiceRequirements(Session session, List<UserRole> studentRoles) {
        RootGraph<ServiceRequirement> serviceRequirementRootGraph = session.createEntityGraph(ServiceRequirement.class, "serviceRequirement.graph");

        return session.createSelectionQuery("select sr from ServiceRequirement sr " +
                        "where sr.userRole in :userPartyRoles ", ServiceRequirement.class)
                .setParameter("userPartyRoles", studentRoles)
                .setEntityGraph(serviceRequirementRootGraph, GraphSemantic.LOAD)
                .getResultStream().collect(Collectors.toSet());
    }

    public static List<ServiceProductSeries> findServiceProductCyclesByScheduleId(Session session, Integer scheduleId) {
        RootGraph<ServiceProductSeries> entityGraph = session.createEntityGraph(ServiceProductSeries.class, ServiceProductSeries.GRAPH);

        return session.createSelectionQuery("from ServiceProductSeries spc " +
                        "join ServiceProduct sp on sp.serviceProductSeries = spc " +
                        "join Schedule s on sp.schedule = s " +
                "where s.id = :id", ServiceProductSeries.class)
                .setParameter("id", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();

    }

    public static List<ServiceProductType> findServiceProductTypesByIdSet(Session session, Set<Integer> serviceProductTypeIdSet) {
        RootGraph<ServiceProductType> productTypeRootGraph = session.createEntityGraph(ServiceProductType.class, ServiceProductType.SERVICE_PRODUCT_TYPE);
        return session.createSelectionQuery("select spt from ServiceProductType spt " +
                "where spt.id in :idSet", ServiceProductType.class)
                .setParameter("idSet", serviceProductTypeIdSet)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<ProviderRole> findPersonProvidersByKnowledgeDomainIdSet(Session session, Set<Integer> knowledgeDomainIdSet) {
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

        Set<Integer> csgIds = fromCycleSubspanJoin.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());

        // Caching the CycleSubspanGroups, because Hibernate is a dumb-ass.
        findCycleSubspanGroupsByIds(openSession, csgIds);

        return fromCycleSubspanJoin;
    }

    public static List<CycleSubspanGroup> findCycleSubspanGroupsByIds(Session openSession, Set<Integer> csgIds) {
        RootGraph<CycleSubspanGroup> entityGraph = openSession.createEntityGraph(CycleSubspanGroup.class, CycleSubspanGroup.CYCLE_SUBSPAN_GROUP);
        return openSession.createSelectionQuery("from CycleSubspanGroup csg " +
                "where csg.id in :cycleSubspanGroups", CycleSubspanGroup.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("cycleSubspanGroups", csgIds)
                .getResultList();
    }

    public static List<ServiceProductDelivery> findServiceProductDeliveriesByScheduleId(Session session, Integer id) {
        RootGraph<ServiceProductDelivery> entityGraph = session.createEntityGraph(ServiceProductDelivery.class, ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH);
        return session.createSelectionQuery("from ServiceProductDelivery spd " +
                "where spd.schedule.id = :id", ServiceProductDelivery.class)
                .setParameter("id", id)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<ServiceProduct> findServiceProductsById(Session session, Set<Long> serviceProductIds) {
        RootGraph<ServiceProduct> entityGraph = session.createEntityGraph(ServiceProduct.class, ServiceProduct.SERVICE_PRODUCT_GRAPH);
        return session.createSelectionQuery("from ServiceProduct sp " +
                "where sp.id in :idSet", ServiceProduct.class)
                .setParameter("idSet", serviceProductIds)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<ServiceProductSeries> findServiceProductCyclesById(Session session, Set<UUID> serviceProductSeriesIds) {
        RootGraph<ServiceProductSeries> entityGraph = session.createEntityGraph(ServiceProductSeries.class, ServiceProductSeries.GRAPH);
        return session.createSelectionQuery("from ServiceProductSeries spc " +
                "where spc.id in :idSet", ServiceProductSeries.class)
                .setParameter("idSet", serviceProductSeriesIds)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static Map<UUID, List<DeliveryAllocation>> findDeliveryAllocationsByServiceProductCycleSchemaIds(Session session, Set<UUID> serviceProductSeriesSchemaIds) {
        RootGraph<DeliveryAllocation> entityGraph = session.createEntityGraph(DeliveryAllocation.class, DeliveryAllocation.SPAN_ALLOCATION_GRAPH);
        List<DeliveryAllocation> deliveryAllocationList = session.createSelectionQuery("from DeliveryAllocation sa " +
                        "join ServiceProductSeriesSchema spcs on sa.serviceProductSeriesSchema.id = spcs.id " +
                        "where spcs.id in :idSet", DeliveryAllocation.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("idSet", serviceProductSeriesSchemaIds)
                .getResultList();

        return deliveryAllocationList.stream().distinct().collect(Collectors.groupingBy(deliveryAllocation -> deliveryAllocation.getServiceProductCycleSchema().getId()));
    }

    public static List<CycleSubspanJoin> findCycleSubspanJoinsBySubspanId(Session session, Integer cycleSubspanId) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinRootGraph = session.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY);
        return session.createSelectionQuery("from CycleSubspanJoin csj " +
                        "join CycleSubspan cs on cs.id = csj.cycleSubspan.id " +
                        "where cs.id = :id", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinRootGraph, GraphSemantic.LOAD)
                .setParameter("id", cycleSubspanId)
                .getResultList();
    }

    public static List<CycleSubspanJoin> findCycleSubspanJoinsByGroupIds(Session session, Set<Integer> cycleSubspanId) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinRootGraph = session.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY);
        return session.createSelectionQuery("from CycleSubspanJoin csj " +
                        "join CycleSubspanGroup csg on csg.id = csj.cycleSubspanGroup.id " +
                        "where csg.id in :idSet", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinRootGraph, GraphSemantic.LOAD)
                .setParameter("idSet", cycleSubspanId)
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

    public static List<ServiceProduct> findServiceProductsFromCycleSubspanGroupAndScheduleId(Session session, CycleSubspanGroup firstCycleSubspanGroup, Integer scheduleId) {
        RootGraph<ServiceProduct> entityGraph = session.createEntityGraph(ServiceProduct.class, ServiceProduct.SERVICE_PRODUCT_GRAPH);
        return session.createSelectionQuery("from ServiceProduct sp " +
                        "join CycleSubspanGroup csg on sp.cycleSubSpanGroup = csg " +
                        "join Schedule s on sp.schedule = s " +
                        "where csg = :group1 " +
                        "and s.id = :scheduleId", ServiceProduct.class)
                .setParameter("group1", firstCycleSubspanGroup)
                .setParameter("scheduleId", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<ServiceProductDelivery> findServiceProductDeliveriesByServiceProductIds(Session session, Set<Long> serviceProductIdSet) {
        RootGraph<ServiceProductDelivery> entityGraph = session.createEntityGraph(ServiceProductDelivery.class, ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH);
        return session.createSelectionQuery("from ServiceProductDelivery spd " +
                        "join ServiceProduct sp on spd.serviceProduct = sp " +
                        "where sp.id in :idSet", ServiceProductDelivery.class)
                .setParameter("idSet", serviceProductIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<ServiceProductDelivery> findServiceProductDeliveriesByServiceProductCycleIdSet(Session session, Set<UUID> serviceProductSeriesIdSet) {
        RootGraph<ServiceProductDelivery> entityGraph = session.createEntityGraph(ServiceProductDelivery.class, ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH);
        return session.createSelectionQuery("from ServiceProductDelivery spd " +
                        "join ServiceProduct sp on spd.serviceProduct = sp " +
                        "join ServiceProductSeries spc on sp.serviceProductSeries = spc " +
                        "where spc.id in :idSet", ServiceProductDelivery.class)
                .setParameter("idSet", serviceProductSeriesIdSet)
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

    public static List<ServiceProductCycleNodeLink> findNodeLinksByQueueTreeNodeIds(Session session, Set<UUID> qTreeNodeIdSet) {
        RootGraph<ServiceProductCycleNodeLink> entityGraph = session.createEntityGraph(ServiceProductCycleNodeLink.class, ServiceProductCycleNodeLink.SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH);
        return session.createSelectionQuery("from ServiceProductCycleNodeLink spcnl " +
                        "join QueueTreeNode qtn on spcnl.queueTreeNode = qtn " +
                        "where qtn.id in :idSet", ServiceProductCycleNodeLink.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("idSet", qTreeNodeIdSet)
                .getResultList();
    }

    public static List<ServiceProductCycleMetric> findServiceProductCycleMetricsByScheduleId(Integer scheduleId, Session session) {
        RootGraph<ServiceProductCycleMetric> entityGraph = session.createEntityGraph(ServiceProductCycleMetric.class, ServiceProductCycleMetric.GRAPH);
        return session.createSelectionQuery("from ServiceProductCycleMetric spcm " +
                        "join Schedule s on spcm.buildMetric.schedule = s " +
                        "where s.id = :id", ServiceProductCycleMetric.class)
                .setParameter("id", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<CarouselOrderItem> findServiceProductOrderItemsFromUserRoleIds(Session session, Set<Integer> userRoleIdSet) {
        RootGraph<CarouselOrderItem> entityGraph = session.createEntityGraph(CarouselOrderItem.class, "ServiceProductCycleOrderItem.Graph");
        List<CarouselOrderItem> idSet = session.createSelectionQuery("from CarouselOrderItem spcoi " +
                        "inner join CarouselOrder spco on spcoi.carouselOrder = spco " +
                        "where spco.serviceUser.id in :idSet", CarouselOrderItem.class)
                .setParameter("idSet", userRoleIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
        return idSet;
    }

    public static List<CarouselOrder> findServiceProductOrdersFromUserRoleIds(Session session, Set<Integer> idSet) {
        RootGraph<CarouselOrder> entityGraph = session.createEntityGraph(CarouselOrder.class, "graph.serviceProductSeriesOrder");
        SelectionQuery<CarouselOrder> selectionQuery = session.createSelectionQuery("from CarouselOrder spco " +
                "inner join UserRole upr on upr = spco.serviceUser " +
                "where upr.id in :serviceUserIdSet", CarouselOrder.class);
        selectionQuery.setParameter("serviceUserIdSet", idSet);
        selectionQuery.setEntityGraph(entityGraph, GraphSemantic.LOAD);
        List<CarouselOrder> resultList = selectionQuery.getResultList();
        return resultList;
    }

    public static List<CarouselOption> findCarouselOptionsByIdSet(Session session, Set<Integer> carouselOptionIdSet) {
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

    public static List<ServiceProductEnrollment> findServiceProductEnrollmentsByScheduleIdAndUserRoleId(Session session, Integer scheduleId, Integer studentId) {
        System.out.println("Student Id: " + studentId);
        System.out.println("Schedule Id: " + scheduleId);

        RootGraph<ServiceProductEnrollment> entityGraph = session.createEntityGraph(ServiceProductEnrollment.class, ServiceProductEnrollment.SCHEDULE_ID_USER_ROLE_ID_CYCLESUBSPAN_ID_SERVICE_PRODUCT_CYCLE_ID);
        return session.createNamedQuery(ServiceProductEnrollment.FIND_BY_SCHEDULE_ID_AND_USER_PARTY_ROLE_ID, ServiceProductEnrollment.class)
                .setParameter("scheduleId", scheduleId)
                .setParameter("userPartyRoleId", studentId)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();

    }

    public static List<PersonNameJoin> findFirstAndLastNamesByPartyIds(Session session, Set<Integer> integers) {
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
        RootGraph<CarouselOrderItem> entityGraph = session.createEntityGraph(CarouselOrderItem.class, CarouselOrderItem.GRAPH);
        return session.createSelectionQuery("from CarouselOrderItem coi " +
                "join CarouselOption co on co.id = coi.assignedCarouselOption.id " +
                "join Carousel c on c.id = co.carousel.id " +
                "join CarouselGroup cg on cg.id = c.carouselGroup.id " +
                "where cg.id = :carouselGroupId", CarouselOrderItem.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .setParameter("carouselGroupId", UUID.fromString(carouselGroupId))
                .getResultList();
    }

    public static List<UserRole> findUserPartyRolesByIdSet(Session session, Set<Integer> userPartyRoleIds) {
        RootGraph<UserRole> entityGraph = session.createEntityGraph(UserRole.class, UserRole.USER_PARTY_ROLE);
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

    public static List<WorkshopTask> findAllOpenWorkshopTasks(Session session) {
        return session.createSelectionQuery("from WorkshopTask wt ", WorkshopTask.class)
                .getResultList();
    }

    public static List<ServiceCompetency> findServiceCompetenciesByServiceProductTypes(Session session, Set<ServiceProductType> serviceProductTypes) {
        return session.createSelectionQuery("from ServiceCompetency sc " +
                        "where sc.serviceProductType in :serviceProductTypes " +
                        "and sc.providerRole.party.class != :partyProxy", ServiceCompetency.class)
                .setParameter("serviceProductTypes", serviceProductTypes)
                .setParameter("partyProxy", PartyProxy.class)
                .getResultList();
    }

    public static List<ServiceProductSeriesSchema> findAllServiceProductSeriesSchemas(Session session) {
        RootGraph<ServiceProductSeriesSchema> entityGraph = session.createEntityGraph(ServiceProductSeriesSchema.class, ServiceProductSeriesSchema.GRAPH);
        return session.createSelectionQuery("from ServiceProductSeriesSchema ", ServiceProductSeriesSchema.class)
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                .getResultList();
    }

    public static List<Event> findAllScheduleEvents(Session session) {
        return session.createSelectionQuery("from Event ", Event.class)
                .getResultList();
    }

    public static List<Event> findScheduleEventsByPartyId(Session session, Integer partyId) {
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

    public static List<ServiceProductType> findAllServiceProductTypes(Session session) {
        return session.createSelectionQuery("from ServiceProductType ", ServiceProductType.class)
                .getResultList();
    }

    public static List<UserRole> findUserRolesByName(Session session, String userRoleName) {
        return session.createSelectionQuery("from UserRole ur " +
                "where ur.name = :name", UserRole.class)
                .setParameter("name", userRoleName)
                .getResultList();
    }

    public static List<ProviderAvailability> findProviderAvailabilitiesFromProviderRoleSet(Session session, Set<ProviderRole> providerRoleSet) {
        return session.createSelectionQuery("from ProviderAvailability pa " +
                        "where pa.providerRole in :providerRole", ProviderAvailability.class)
                .setParameter("providerRole", providerRoleSet)
                .getResultList();
    }


    public static List<ProviderAvailability> findProviderAvailabilitiesFromProviderRoleId(Session session, Integer providerRoleId) {
        return session.createSelectionQuery("from ProviderAvailability pa " +
                        "where pa.providerRole.id = :id", ProviderAvailability.class)
                .setParameter("id", providerRoleId)
                .getResultList();
    }

    public static List<CycleSubspan> findAllCycleSubspans(Session session, Integer cycleId) {
        return session.createSelectionQuery("from CycleSubspan cs " +
                        "join Cycle c on cs.parentCycle = c " +
                        "where c.id = :cycleId", CycleSubspan.class)
                .setParameter("cycleId", cycleId)
                .getResultList();
    }

    public static List<ProviderAvailability> findProviderAvailabilitiesFromProviderRoleIdSet(Session session, Set<Integer> integers) {
        return session.createSelectionQuery("from ProviderAvailability pr " +
                "where providerRole.id in :idSet", ProviderAvailability.class)
                .setParameter("idSet", integers)
                .getResultList();
    }

    public static List<ProviderRole> findProviderRolesFromIdSet(Session session, Set<Integer> integers) {
        return session.createSelectionQuery("from ProviderRole pr " +
                "where pr.id in :idSet", ProviderRole.class)
                .setParameter("idSet", integers)
                .getResultList();
    }

    public static List<CycleSubspan> findCycleSubspansByIdSet(Session session, Set<Integer> cycleSubspanIdSet) {
        return session.createSelectionQuery("from CycleSubspan cs " +
                "where cs.id in :idSet", CycleSubspan.class)
                .setParameter("idSet", cycleSubspanIdSet)
                .getResultList();

    }

    public static List<ServiceCompetency> findServiceCompetenciesByIdSet(Session session, Set<Long> idSet) {
        return session.createSelectionQuery("from ServiceCompetency sc " +
                "where sc.id in :idSet", ServiceCompetency.class)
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

    public static WorkshopTask findWorkshopTaskById(Long id, Session session) {
        return session.createSelectionQuery("from WorkshopTask wt " +
                        "where wt.id = :id", WorkshopTask.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    public static Event findScheduleEventById(Session session, UUID id) {
        return session.createSelectionQuery("from Event e " +
                "where e.id = :id", Event.class)
                .setParameter("id", id)
                .uniqueResult();
    }
}
