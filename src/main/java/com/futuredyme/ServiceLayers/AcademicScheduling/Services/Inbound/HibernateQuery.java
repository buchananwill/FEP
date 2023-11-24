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
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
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

        session.createSelectionQuery("from PersonNameJoin pnj " +
                        "where pnj.person.id in :idSet " +
                        "and pnj.nameOrdinal in :nameOrdinalSet", PersonNameJoin.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("idSet", integerIntegerMap.values())
                .setParameter("nameOrdinalSet", Set.of(0,1))
                .getResultList();

        List<PersonNameJoin> personNameJoins = session.createSelectionQuery("from PersonNameJoin pnj " +
                        "inner join fetch Person p on p.id = pnj.person.id " +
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
}
