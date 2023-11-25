package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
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
}
