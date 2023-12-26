package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound;

import com.futuredyme.GenericData.CarouselScheduling.CarouselGroup;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOption;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.GenericData.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Scheduling.EntityGraphNames;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrder;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.GenericData.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProduct;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductCycle;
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
    public static List<UserPartyRole> getStudentRoles(Session openSession) {
        return openSession.createSelectionQuery("select upr from UserPartyRole upr " +
                        "where upr.name = :name ", UserPartyRole.class)
                .setParameter("name", PartyTypes.STUDENT_USER_ROLE_NAME)
                .setEntityGraph(getUserPartyRoleGraph(openSession), GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<UserPartyRole> getUserRolesByPartyIdSet(Session session, Set<Integer> idSet) {
        RootGraph<UserPartyRole> entityGraph = session.createEntityGraph(UserPartyRole.class, EntityGraphNames.USER_PARTY_ROLE);
        return session.createSelectionQuery("select upr from UserPartyRole upr " +
                "join Person p on p = upr.partyAssignedToRole " +
                "where p.id in :idSet", UserPartyRole.class)
                .setParameter("idSet", idSet)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static SelectionQuery<UserPartyRole> addUserRoleEntityGraph(SelectionQuery<UserPartyRole> selectionQuery, Session session) {
        RootGraph<UserPartyRole> userPartyRoleGraph = getUserPartyRoleGraph(session);
        return selectionQuery.setEntityGraph(userPartyRoleGraph, GraphSemantic.FETCH);

    }

    private static RootGraph<UserPartyRole> getUserPartyRoleGraph(Session openSession) {
        return openSession.createEntityGraph(UserPartyRole.class, "userPartyRole");
    }

    public static List<PersonNameJoin> getPersonNameJoinsByNameValue(Session session, String nameValue) {
        RootGraph<PersonNameJoin> entityGraph = session.createEntityGraph(PersonNameJoin.class, "graph.personNameJoin");
        return session.createNamedQuery("PersonNameJoin.findByPersonName_ValueIgnoreCaseAndPerson_Id", PersonNameJoin.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("value", "%" + nameValue + "%")
                .setParameter("ordinalSet", Set.of(0,1))
                .getResultList();
    }

    public static Map<Integer, List<PersonNameJoin>> getPartyIdToNameMap(Session session, Map<Integer, Integer> roleIdPartyIdMap) {
        RootGraph<PersonNameJoin> entityGraph = session.createEntityGraph(PersonNameJoin.class, "graph.personNameJoin");

        List<PersonNameJoin> personNameJoins = session.createSelectionQuery("from PersonNameJoin pnj " +
                        "join Person p on pnj.person = p " +
                        "where p.id in :partyIdSet " +
                        "and pnj.nameOrdinal in :ordinalSet", PersonNameJoin.class)
                .setParameter("partyIdSet", roleIdPartyIdMap.values())
                .setParameter("ordinalSet", Set.of(0, 1))
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();

        return personNameJoins.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));


    }

    public static String getDisplayNameFromList(List<PersonNameJoin> personNameJoins) {
        List<PersonNameJoin> list = personNameJoins.stream().sorted(Comparator.comparing(PersonNameJoin::getNameOrdinal)).toList();
        StringBuilder stringBuilder = new StringBuilder(list.get(0).getPersonName().toString());
        if (personNameJoins.size() > 1) {
            stringBuilder.append(",");
            for (int i = 1; i < personNameJoins.size(); i++) {
                stringBuilder.append(" ");
                stringBuilder.append(personNameJoins.get(i).getPersonName().toString());
            }
        }

        return stringBuilder.toString();
    }

    public static List<KnowledgeLevel> findKnowledgeLevelByServiceCategoryName(Session openSession, String serviceCategory) {
        return openSession.createSelectionQuery("from KnowledgeLevel kl " +
                        "where kl.serviceCategory.name = :name", KnowledgeLevel.class)
                .setParameter("name", serviceCategory)
                .getResultList();
    }

    public static Map<KnowledgeLevel, Set<ServiceProductType>> findServiceProductTypesByKnowledgeLevel(Session openSession, Set<KnowledgeLevel> knowledgeLevelSet) {
        RootGraph<ServiceProductType> productTypeRootGraph = openSession.createEntityGraph(ServiceProductType.class, EntityGraphNames.SERVICE_PRODUCT_TYPE);
        SelectionQuery<ServiceProductType> selectionQuery = openSession.createSelectionQuery(
                "select spt from ServiceProductType spt " +
                        "where spt.knowledgeLevel in :knowledgeLevelSet ",
                ServiceProductType.class);

        selectionQuery
                .setParameter("knowledgeLevelSet", knowledgeLevelSet)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.FETCH);
        List<ServiceProductType> resultList = selectionQuery.getResultList();

        Map<KnowledgeLevel, Set<ServiceProductType>> responseSet = new HashMap<>();
        resultList.forEach(serviceProductType -> {
            responseSet.computeIfAbsent(serviceProductType.getKnowledgeLevel(), k -> new HashSet<>()).add(serviceProductType);
        });

        return responseSet;

    }

    public static Map<ServiceProductType, Set<ServiceProductCycleSchema>> findServiceProductSchemasByServiceProductType(Session openSession, Set<ServiceProductType> subjectProductTypeSet) {
        Map<ServiceProductType, Set<ServiceProductCycleSchema>> productTypeSetMap = new HashMap<>();

        RootGraph<ServiceProductCycleSchema> cycleSchemaRootGraph = openSession.createEntityGraph(ServiceProductCycleSchema.class, EntityGraphNames.SERVICE_PRODUCT_CYCLE_SCHEMA);
        Query<ServiceProductCycleSchema> namedQuery = openSession.createNamedQuery("ServiceProductCycleSchema.findByServiceProductType", ServiceProductCycleSchema.class);
        namedQuery.setParameter("serviceProductTypeSet", subjectProductTypeSet);
        namedQuery.setEntityGraph(cycleSchemaRootGraph, GraphSemantic.FETCH);
        namedQuery.getResultList()
                .forEach(serviceProductCycleSchema -> {
                    productTypeSetMap.computeIfAbsent(serviceProductCycleSchema.getServiceProductType(), k -> new HashSet<>()).add(serviceProductCycleSchema);
                });

        return productTypeSetMap;
    }

    public static Set<ServiceRequirement> findServiceRequirements(Session openSession, Set<UserPartyRole> userPartyRoles, Set<KnowledgeLevel> knowledgeLevelSet) {
        return openSession.createSelectionQuery("select sr from ServiceRequirement sr " +
                "where sr.userPartyRole in :userPartyRoles " +
                "and sr.knowledgeLevel in :knowledgeLevelSet", ServiceRequirement.class)
                .setParameter("userPartyRoles", userPartyRoles)
                .setParameter("knowledgeLevelSet", knowledgeLevelSet)
                .getResultStream().collect(Collectors.toSet());
    }

    public static Set<ServiceRequirement> findServiceRequirements(Session session, List<UserPartyRole> studentRoles) {
        RootGraph<ServiceRequirement> serviceRequirementRootGraph = session.createEntityGraph(ServiceRequirement.class, "serviceRequirement.graph");

        return session.createSelectionQuery("select sr from ServiceRequirement sr " +
                        "where sr.userPartyRole in :userPartyRoles ", ServiceRequirement.class)
                .setParameter("userPartyRoles", studentRoles)
                .setEntityGraph(serviceRequirementRootGraph, GraphSemantic.FETCH)
                .getResultStream().collect(Collectors.toSet());
    }

    public static List<ServiceProductCycle> findServiceProductCyclesByScheduleId(Session session, Integer scheduleId) {
        RootGraph<ServiceProductCycle> entityGraph = session.createEntityGraph(ServiceProductCycle.class, ServiceProductCycle.SERVICE_PRODUCT_CYCLE_GRAPH);

        return session.createSelectionQuery("from ServiceProductCycle spc " +
                        "join Schedule s on spc.schedule = s " +
                "where s.id = :id", ServiceProductCycle.class)
                .setParameter("id", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();

    }

    public static List<ServiceProductType> findServiceProductTypesByIdSet(Session session, Set<Integer> serviceProductTypeIdSet) {
        RootGraph<ServiceProductType> productTypeRootGraph = session.createEntityGraph(ServiceProductType.class, EntityGraphNames.SERVICE_PRODUCT_TYPE);
        return session.createSelectionQuery("select spt from ServiceProductType spt " +
                "where spt.id in :idSet", ServiceProductType.class)
                .setParameter("idSet", serviceProductTypeIdSet)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<ProviderPartyRole> findServicePersonProvidersByKnowledgeDomainIdSet(Session session, Set<Integer> knowledgeDomainIdSet) {
        RootGraph<ProviderPartyRole> entityGraph = session.createEntityGraph(ProviderPartyRole.class, "providerPartyRole.subgraph");
        return session.createSelectionQuery("select ppr from ProviderPartyRole ppr " +
                "join KnowledgeDomain kd on ppr.knowledgeDomain = kd " +
                "inner join Person p on p = ppr.partyAssignedToRole " +
                "where kd.id in :idSet", ProviderPartyRole.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("idSet", knowledgeDomainIdSet)
                .getResultList();
    }

    @NotNull
    public static List<CycleSubspanJoin> findAllCycleSubspanJoins(Session openSession) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinsGraph = openSession.createEntityGraph(CycleSubspanJoin.class, EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH);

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
        RootGraph<CycleSubspanGroup> entityGraph = openSession.createEntityGraph(CycleSubspanGroup.class, EntityGraphNames.CYCLE_SUBSPAN_GROUP);
        return openSession.createSelectionQuery("from CycleSubspanGroup csg " +
                "where csg.id in :cycleSubspanGroups", CycleSubspanGroup.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("cycleSubspanGroups", csgIds)
                .getResultList();
    }

    public static List<ServiceProductDelivery> findServiceProductDeliveriesByScheduleId(Session session, Integer id) {
        RootGraph<ServiceProductDelivery> entityGraph = session.createEntityGraph(ServiceProductDelivery.class, ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH);
        return session.createSelectionQuery("from ServiceProductDelivery spd " +
                "where spd.schedule.id = :id", ServiceProductDelivery.class)
                .setParameter("id", id)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<ServiceProduct> findServiceProductsById(Session session, Set<Long> serviceProductIds) {
        RootGraph<ServiceProduct> entityGraph = session.createEntityGraph(ServiceProduct.class, ServiceProduct.SERVICE_PRODUCT_GRAPH);
        return session.createSelectionQuery("from ServiceProduct sp " +
                "where sp.id in :idSet", ServiceProduct.class)
                .setParameter("idSet", serviceProductIds)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<ServiceProductCycle> findServiceProductCyclesById(Session session, Set<UUID> serviceProductCycleIds) {
        RootGraph<ServiceProductCycle> entityGraph = session.createEntityGraph(ServiceProductCycle.class, ServiceProductCycle.SERVICE_PRODUCT_CYCLE_GRAPH);
        return session.createSelectionQuery("from ServiceProductCycle spc " +
                "where spc.id in :idSet", ServiceProductCycle.class)
                .setParameter("idSet", serviceProductCycleIds)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static Map<UUID, List<DeliveryAllocation>> findDeliveryAllocationsByServiceProductCycleSchemaIds(Session session, Set<UUID> serviceProductCycleSchemaIds) {
        RootGraph<DeliveryAllocation> entityGraph = session.createEntityGraph(DeliveryAllocation.class, DeliveryAllocation.SPAN_ALLOCATION_GRAPH);
        List<DeliveryAllocation> deliveryAllocationList = session.createSelectionQuery("from DeliveryAllocation sa " +
                        "join ServiceProductCycleSchema spcs on sa.serviceProductCycleSchema.id = spcs.id " +
                        "where spcs.id in :idSet", DeliveryAllocation.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("idSet", serviceProductCycleSchemaIds)
                .getResultList();

        return deliveryAllocationList.stream().distinct().collect(Collectors.groupingBy(deliveryAllocation -> deliveryAllocation.getServiceProductCycleSchema().getId()));
    }

    public static List<CycleSubspanJoin> findCycleSubspanJoinsBySubspanId(Session session, Integer cycleSubspanId) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinRootGraph = session.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY);
        return session.createSelectionQuery("from CycleSubspanJoin csj " +
                        "join CycleSubspan cs on cs.id = csj.cycleSubspan.id " +
                        "where cs.id = :id", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinRootGraph, GraphSemantic.FETCH)
                .setParameter("id", cycleSubspanId)
                .getResultList();
    }

    public static List<CycleSubspanJoin> findCycleSubspanJoinsByGroupIds(Session session, Set<Integer> cycleSubspanId) {
        RootGraph<CycleSubspanJoin> cycleSubspanJoinRootGraph = session.createEntityGraph(CycleSubspanJoin.class, CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY);
        return session.createSelectionQuery("from CycleSubspanJoin csj " +
                        "join CycleSubspanGroup csg on csg.id = csj.cycleSubspanGroup.id " +
                        "where csg.id in :idSet", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinRootGraph, GraphSemantic.FETCH)
                .setParameter("idSet", cycleSubspanId)
                .getResultList();
    }

    public static CycleSubspan findCycleSubspanById(Session session, long firstPeriod) {
        RootGraph<CycleSubspan> entityGraph = session.createEntityGraph(CycleSubspan.class, CycleSubspan.CYCLE_SUBSPANS_AND_TIME_SPANS_AND_PARENT_CYCLE);

        return session.createSelectionQuery("from CycleSubspan css " +
                        "where css.id = :id1", CycleSubspan.class)
                .setParameter("id1", firstPeriod)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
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
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<ServiceProductDelivery> findServiceProductDeliveriesByServiceProductIds(Session session, Set<Long> serviceProductIdSet) {
        RootGraph<ServiceProductDelivery> entityGraph = session.createEntityGraph(ServiceProductDelivery.class, ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH);
        return session.createSelectionQuery("from ServiceProductDelivery spd " +
                        "join ServiceProduct sp on spd.serviceProduct = sp " +
                        "where sp.id in :idSet", ServiceProductDelivery.class)
                .setParameter("idSet", serviceProductIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<ServiceProductDelivery> findServiceProductDeliveriesByServiceProductCycleIdSet(Session session, Set<UUID> serviceProductCycleIdSet) {
        RootGraph<ServiceProductDelivery> entityGraph = session.createEntityGraph(ServiceProductDelivery.class, ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH);
        return session.createSelectionQuery("from ServiceProductDelivery spd " +
                        "join ServiceProduct sp on spd.serviceProduct = sp " +
                        "join ServiceProductCycle spc on sp.serviceProductCycle = spc " +
                        "where spc.id in :idSet", ServiceProductDelivery.class)
                .setParameter("idSet", serviceProductCycleIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<QueueTreeNode> findQueueTreeNodesFromBuildMetricId(Session session, UUID buildMetricId) {
        RootGraph<QueueTreeNode> entityGraph = session.createEntityGraph(QueueTreeNode.class, QueueTreeNode.QUEUE_TREE_NODE_GRAPH);
        return session.createSelectionQuery("from QueueTreeNode qtn " +
                        "join BuildMetric bm on qtn.buildMetric = bm " +
                        "where bm.id = :id", QueueTreeNode.class)
                .setParameter("id", buildMetricId)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<ServiceProductCycleNodeLink> findNodeLinksByQueueTreeNodeIds(Session session, Set<UUID> qTreeNodeIdSet) {
        RootGraph<ServiceProductCycleNodeLink> entityGraph = session.createEntityGraph(ServiceProductCycleNodeLink.class, ServiceProductCycleNodeLink.SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH);
        return session.createSelectionQuery("from ServiceProductCycleNodeLink spcnl " +
                        "join QueueTreeNode qtn on spcnl.queueTreeNode = qtn " +
                        "where qtn.id in :idSet", ServiceProductCycleNodeLink.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("idSet", qTreeNodeIdSet)
                .getResultList();
    }

    public static List<ServiceProductCycleMetric> findServiceProductCycleMetricsByScheduleId(Integer scheduleId, Session session) {
        RootGraph<ServiceProductCycleMetric> entityGraph = session.createEntityGraph(ServiceProductCycleMetric.class, ServiceProductCycleMetric.SERVICE_PRODUCT_CYCLE_METRIC_GRAPH);
        return session.createSelectionQuery("from ServiceProductCycleMetric spcm " +
                        "join Schedule s on spcm.buildMetric.schedule = s " +
                        "where s.id = :id", ServiceProductCycleMetric.class)
                .setParameter("id", scheduleId)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<CarouselOrderItem> findServiceProductOrderItemsFromUserRoleIds(Session session, Set<Integer> userRoleIdSet) {
        RootGraph<CarouselOrderItem> entityGraph = session.createEntityGraph(CarouselOrderItem.class, "ServiceProductCycleOrderItem.Graph");
        List<CarouselOrderItem> idSet = session.createSelectionQuery("from CarouselOrderItem spcoi " +
                        "inner join CarouselOrder spco on spcoi.carouselOrder = spco " +
                        "where spco.serviceUser.id in :idSet", CarouselOrderItem.class)
                .setParameter("idSet", userRoleIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
        return idSet;
    }

    public static List<CarouselOrder> findServiceProductOrdersFromUserRoleIds(Session session, Set<Integer> idSet) {
        RootGraph<CarouselOrder> entityGraph = session.createEntityGraph(CarouselOrder.class, "graph.serviceProductCycleOrder");
        SelectionQuery<CarouselOrder> selectionQuery = session.createSelectionQuery("from CarouselOrder spco " +
                "inner join UserPartyRole upr on upr = spco.serviceUser " +
                "where upr.id in :serviceUserIdSet", CarouselOrder.class);
        selectionQuery.setParameter("serviceUserIdSet", idSet);
        selectionQuery.setEntityGraph(entityGraph, GraphSemantic.FETCH);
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
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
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
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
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
                    .setEntityGraph(entityGraph, GraphSemantic.FETCH)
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
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static List<CarouselOrderItem> findCarouselOrderItemsByCarouselGroupId(Session session, String carouselGroupId) {
        RootGraph<CarouselOrderItem> entityGraph = session.createEntityGraph(CarouselOrderItem.class, CarouselOrderItem.GRAPH);
        return session.createSelectionQuery("from CarouselOrderItem coi " +
                "join CarouselOption co on co.id = coi.assignedCarouselOption.id " +
                "join Carousel c on c.id = co.carousel.id " +
                "join CarouselGroup cg on cg.id = c.carouselGroup.id " +
                "where cg.id = :carouselGroupId", CarouselOrderItem.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("carouselGroupId", UUID.fromString(carouselGroupId))
                .getResultList();
    }

    public static List<UserPartyRole> findUserPartyRolesByIdSet(Session session, Set<Integer> userPartyRoleIds) {
        RootGraph<UserPartyRole> entityGraph = session.createEntityGraph(UserPartyRole.class, EntityGraphNames.USER_PARTY_ROLE);
        return session.createSelectionQuery("from UserPartyRole upr " +
                "where upr.id in :idSet", UserPartyRole.class)
                .setParameter("idSet", userPartyRoleIds)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
    }
}
