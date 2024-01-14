package com.futuredyme.ServiceLayers.Inbound;

import com.futuredyme.GenericData.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.SelectionQuery;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Utils {
    public static SelectionQuery<UserRole> getUserRoleEntityGraph(SelectionQuery<UserRole> selectionQuery, Session session) {
        RootGraph<UserRole> userPartyRoleGraph = getUserPartyRoleGraph(session);
        return selectionQuery.setEntityGraph(userPartyRoleGraph, GraphSemantic.LOAD);

    }

    static RootGraph<UserRole> getUserPartyRoleGraph(Session openSession) {
        return openSession.createEntityGraph(UserRole.class, "userPartyRole");
    }

    public static Map<Integer, List<PersonNameJoin>> getPartyIdToNameMap(Session session, Map<Integer, Integer> roleIdPartyIdMap) {
        RootGraph<PersonNameJoin> entityGraph = session.createEntityGraph(PersonNameJoin.class, "graph.personNameJoin");

        List<PersonNameJoin> personNameJoins = session.createSelectionQuery("from PersonNameJoin pnj " +
                        "join Person p on pnj.person = p " +
                        "where p.id in :partyIdSet " +
                        "and pnj.nameOrdinal in :ordinalSet", PersonNameJoin.class)
                .setParameter("partyIdSet", roleIdPartyIdMap.values())
                .setParameter("ordinalSet", Set.of(0, 1))
                .setEntityGraph(entityGraph, GraphSemantic.LOAD)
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
}
