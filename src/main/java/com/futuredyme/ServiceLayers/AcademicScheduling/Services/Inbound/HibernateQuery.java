package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocation;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.Services.ServiceProductTypeClosure;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.Query;
import org.hibernate.query.SelectionQuery;

import java.util.*;
import java.util.stream.Collectors;

public class HibernateQuery {
    public static List<UserPartyRole> getStudentRoles(Session openSession) {
        Query<UserPartyRole> name = openSession.createNamedQuery("UserPartyRole.findByName", UserPartyRole.class)
                .setParameter("name", PartyTypes.STUDENT_USER_ROLE_NAME);

        addUserRoleEntityGraph(name, openSession);

        return name.getResultList();

//        SelectionQuery<UserPartyRole> studentRoleName = openSession.createSelectionQuery(
//                "from UserPartyRole upr " +
//                        "where upr.name = :roleName", UserPartyRole.class)
//                .setParameter("roleName", PartyTypes.STUDENT_USER_ROLE_NAME);
//        studentRoleName = addUserRoleEntityGraph(studentRoleName, openSession);
//        return studentRoleName.getResultList();
    }

    public static List<UserPartyRole> getUserRolesByPartyIdSet(Session session, Set<Integer> idSet) {
        Query<UserPartyRole> idSetQuery = session.createNamedQuery("UserPartyRole.findByPartyAssignedToRole_Id", UserPartyRole.class)
                .setParameter("idSet", idSet);

        addUserRoleEntityGraph(idSetQuery, session);
        return idSetQuery.getResultList();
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
        return session.createNamedQuery("PersonNameJoin.findByPersonNameAndNameOrdinalSet", PersonNameJoin.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("personName", "%" + nameValue + "%")
                .setParameter("nameOrdinalSet", Set.of(0,1))
                .getResultList();
    }

    public static Map<Integer, String> getRoleIdToNameMap(Session session, Map<Integer, Integer> integerIntegerMap) {
        RootGraph<PersonNameJoin> entityGraph = session.createEntityGraph(PersonNameJoin.class, "graph.personNameJoin");

        session.createNamedQuery("PersonNameJoin.findByPerson_IdAndNameOrdinalSet", PersonNameJoin.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("idSet", integerIntegerMap.values())
                .setParameter("nameOrdinalSet", Set.of(0,1))
                .getResultList();

        List<PersonNameJoin> personNameJoins = session.createSelectionQuery("from PersonNameJoin pnj " +
                        "join fetch Person p on p.id = pnj.person.id " +
                        "where pnj.nameOrdinal in :nameOrdinals " +
                        "and p.id in :setOfPartyIds", PersonNameJoin.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("nameOrdinals", Set.of(0, 1))
                .setParameter("setOfPartyIds", integerIntegerMap.values())
                .getResultList();

        Map<Integer, List<PersonNameJoin>> collect = personNameJoins.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));

        Map<Integer, String> userIdToNameMap = new HashMap<>();
        integerIntegerMap.forEach((key, value) -> userIdToNameMap.put(key, getDisplayNameFromList(collect.get(value))));
        return userIdToNameMap;
    }

    private static String getDisplayNameFromList(List<PersonNameJoin> personNameJoins) {
        personNameJoins.sort(Comparator.comparing(PersonNameJoin::getNameOrdinal));
        StringBuilder stringBuilder = new StringBuilder(personNameJoins.get(0).getPersonName().toString());
        if (personNameJoins.size() > 1) {
            stringBuilder.append(",");
            for (int i = 1; i < personNameJoins.size(); i++) {
                stringBuilder.append(" ");
                stringBuilder.append(personNameJoins.get(i).getPersonName().toString());
            }
        }

        return stringBuilder.toString();
    }

    public static List<ServiceProductCycleSchema> getFromServiceProductCycleSchema(Session openSession) {
        RootGraph<ServiceProductTypeClosure> closureGraph = openSession.createEntityGraph(ServiceProductTypeClosure.class, EntityGraphNames.SERVICE_PRODUCT_TYPE_CLOSURE);
        RootGraph<ServiceProductType> productTypeRootGraph = openSession.createEntityGraph(ServiceProductType.class, EntityGraphNames.SERVICE_PRODUCT_TYPE);
        RootGraph<SpanAllocation> spanAllocationRootGraph = openSession.createEntityGraph(SpanAllocation.class, EntityGraphNames.SPAN_ALLOCATION);
        RootGraph<ServiceProductCycleSchema> cycleSchemaRootGraph = openSession.createEntityGraph(ServiceProductCycleSchema.class, EntityGraphNames.SERVICE_PRODUCT_CYCLE_SCHEMA);

        List<ServiceProductTypeClosure> fromServiceProductTypeClosure = openSession.createSelectionQuery("from ServiceProductTypeClosure", ServiceProductTypeClosure.class).setEntityGraph(closureGraph, GraphSemantic.FETCH).getResultList();
        List<ServiceProductType> fromServiceProductType = openSession.createSelectionQuery("from ServiceProductType ", ServiceProductType.class).setEntityGraph(productTypeRootGraph, GraphSemantic.FETCH).getResultList();
        List<SpanAllocation> spanAllocationList = openSession.createSelectionQuery("from SpanAllocation ", SpanAllocation.class).setEntityGraph(spanAllocationRootGraph, GraphSemantic.FETCH).getResultList();


        return openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).setEntityGraph(cycleSchemaRootGraph, GraphSemantic.FETCH).getResultList();
    }

    private static Cycle getCycle(Session openSession) {
        RootGraph<CycleSubspan> cycleSubspanRootGraph = openSession.createEntityGraph(CycleSubspan.class, EntityGraphNames.CYCLE_SUBSPANS_AND_TIME_SPANS_AND_PARENT_CYCLE);
        RootGraph<CycleSubspanJoin> cycleSubspanJoinsGraph = openSession.createEntityGraph(CycleSubspanJoin.class, EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH);
        RootGraph<CycleSubspanGroup> cycleSubspanGroup = openSession.createEntityGraph(CycleSubspanGroup.class, "cycleSubspanGroup");

        List<CycleSubspan> fromCycleSubspan = openSession.createSelectionQuery("from CycleSubspan ", CycleSubspan.class).setEntityGraph(cycleSubspanRootGraph, GraphSemantic.FETCH).getResultList();
        List<CycleSubspanJoin> fromCycleSubspanJoin = openSession.createSelectionQuery("from CycleSubspanJoin ", CycleSubspanJoin.class).setEntityGraph(cycleSubspanJoinsGraph, GraphSemantic.FETCH).getResultList();
        List<CycleSubspanGroup> fromCycleSubspanGroup = openSession.createSelectionQuery("from CycleSubspanGroup ", CycleSubspanGroup.class).setEntityGraph(cycleSubspanGroup, GraphSemantic.FETCH).getResultList();

        if (fromCycleSubspan.isEmpty()) throw new IllegalStateException("No subspans found!");
        return fromCycleSubspan.get(0).getParentCycle();
    }

    public static List<ServiceProductType> findServiceProductTypeByServiceCategoryTypeName(Session openSession, String serviceCategoryTypeName) {
        RootGraph<ServiceProductType> productTypeRootGraph = openSession.createEntityGraph(ServiceProductType.class, EntityGraphNames.SERVICE_PRODUCT_TYPE);
        return openSession.createNamedQuery("ServiceProductType.findByServiceCategoryTypeName", ServiceProductType.class)
                .setEntityGraph(productTypeRootGraph, GraphSemantic.FETCH)
                .setParameter("name", serviceCategoryTypeName)
                .getResultList();
    }

    public static Map<ServiceProductType, Set<ServiceProductType>> findServiceProductTypesByParentTypeAndDepth(Session openSession, Set<ServiceProductType> serviceProductTypeSet, Integer depth) {
        RootGraph<ServiceProductTypeClosure> entityGraph = openSession.createEntityGraph(ServiceProductTypeClosure.class, EntityGraphNames.SERVICE_PRODUCT_TYPE_CLOSURE);

        SelectionQuery<ServiceProductTypeClosure> selectionQuery = openSession.createSelectionQuery(
                "select sptc from ServiceProductTypeClosure sptc " +
                        "join sptc.ancestor as sptca " +
                        "join sptc.descendant as sptd " +
                        "where sptc.depth = :depth " +
                        "and sptca in :parentTypeSet",
                ServiceProductTypeClosure.class
        );
        selectionQuery.setEntityGraph(entityGraph, GraphSemantic.FETCH);

        selectionQuery.setParameter("depth", depth);
        selectionQuery.setParameter("parentTypeSet", serviceProductTypeSet);
        List<ServiceProductTypeClosure> resultList = selectionQuery.getResultList();

        Map<ServiceProductType, Set<ServiceProductType>> responseSet = new HashMap<>();
        resultList.forEach(serviceProductTypeClosure -> {
            responseSet.computeIfAbsent(serviceProductTypeClosure.getAncestor(), k -> new HashSet<>()).add(serviceProductTypeClosure.getDescendant());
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
}
