package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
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

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HibernateQuery {
    public static List<UserPartyRole> getStudentRoles(Session openSession) {
        RootGraph<UserPartyRole> userPartyRoleGraph = openSession.createEntityGraph(UserPartyRole.class, "userPartyRole");
        return openSession.createSelectionQuery("from UserPartyRole upr " +
                        "where upr.roleName = :studentRoleName", UserPartyRole.class)
                .setParameter("studentRoleName", PartyTypes.STUDENT_USER_ROLE_NAME)
                .setEntityGraph(userPartyRoleGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    public static Map<Long, Person> getPersonsFromRoleIds(Session session, Set<Integer> setOfRoleIds) {
        RootGraph<Person> entityGraph = session.createEntityGraph(Person.class, EntityGraphNames.GRAPH_PERSON_WITH_FIRST_AND_LAST_NAMES);
        return session.createSelectionQuery("from Person p " +
                "join UserPartyRole upr on upr.partyAssignedToRole.party_id = p.party_id " +
                "where upr.partyRoleId in :setOfRoleIds", Person.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("setOfRoleIds", setOfRoleIds)
                .getResultList()
                .stream()
                .collect(Collectors.toMap(
                        Party::getParty_id,
                        person -> person
                ));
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
}
