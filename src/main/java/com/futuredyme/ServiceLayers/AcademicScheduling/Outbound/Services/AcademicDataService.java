package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services;

import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AcademicDataService {

    private  final SessionFactory sessionFactory;

    public AcademicDataService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public static KnowledgeDomain getServiceProductCategory(Session session, String serviceCategoryName) {
        return session.createSelectionQuery("from KnowledgeDomain spc " +
                "where spc.name = :serviceCategoryName" , KnowledgeDomain.class)
                .setParameter("serviceCategoryName", serviceCategoryName)
                .uniqueResult();
    }

    public static WorkTaskType getServiceProductType(Session session, String serviceProductTypeName) {
        return session.createSelectionQuery("from WorkTaskType spt " +
                        "where spt.name = :serviceProductTypeName" , WorkTaskType.class)
                .setParameter("serviceProductTypeName", serviceProductTypeName)
                .uniqueResult();
    }


    public static List<ProviderRole> getPersonProvidersForCategory(Session openSession, KnowledgeDomain key) {
        return openSession.createSelectionQuery("from ProviderRole ppr " +
                        "join fetch ppr.party " +
                "where ppr.knowledgeDomain = :categoryKey", ProviderRole.class)
                .setParameter("categoryKey", key)
                .getResultList()
                .stream().filter(ppr -> ppr.getParty() instanceof Person).toList();
    }

    public static KnowledgeLevel getKnowledgeLevel(Integer yearGroupRankInt, Session session) {
        RootGraph<KnowledgeLevel> serviceCategoryAndType = session.createEntityGraph(KnowledgeLevel.class, "KnowledgeLevel.graph");
        return session.createSelectionQuery("from KnowledgeLevel kl " +
                        "where kl.levelOrdinal = :levelOrdinal", KnowledgeLevel.class)
                .setParameter("levelOrdinal", yearGroupRankInt)
                .setEntityGraph(serviceCategoryAndType, GraphSemantic.FETCH)
                .uniqueResult();
    }

    @NotNull
    public static Set<WorkTaskType> getServiceProductTypeSet(Session session, KnowledgeLevel knowledgeLevel) {
        return new HashSet<>(
                session.createSelectionQuery("from WorkTaskType spt " +
                                "where spt.knowledgeLevel = :knowledgeLevel", WorkTaskType.class)
                        .setParameter("knowledgeLevel", knowledgeLevel)
                        .getResultList()
        );
    }
}
