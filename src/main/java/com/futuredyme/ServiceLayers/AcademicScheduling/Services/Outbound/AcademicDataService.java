package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.Query;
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

    public static ServiceProductType getServiceProductType(Session session, String serviceProductTypeName) {
        return session.createSelectionQuery("from ServiceProductType spt " +
                        "where spt.name = :serviceProductTypeName" , ServiceProductType.class)
                .setParameter("serviceProductTypeName", serviceProductTypeName)
                .uniqueResult();
    }

    public static <T> T getUniquelyNamedEntityByName(Session session, String entityName, Class<T> requestedClass) {
        String queryString = "from " + requestedClass.getName() + " as entity where entity.name = :entityName";
        Query<T> query = session.createQuery(queryString, requestedClass);
        query.setParameter("entityName", entityName);
        return query.uniqueResult();
    }


    public static List<ProviderPartyRole> getPersonProvidersForCategory(Session openSession, KnowledgeDomain key) {
        return openSession.createSelectionQuery("from ProviderPartyRole ppr " +
                        "join fetch ppr.partyAssignedToRole " +
                "where ppr.providerRoleType.serviceProductType.serviceCategory = :categoryKey", ProviderPartyRole.class)
                .setParameter("categoryKey", key)
                .getResultList()
                .stream().filter(ppr -> ppr.getPartyAssignedToRole() instanceof Person).toList();
    }

    public static KnowledgeLevel getKnowledgeLevel(Integer yearGroupRankInt, Session session) {
        RootGraph<KnowledgeLevel> serviceCategoryAndType = session.createEntityGraph(KnowledgeLevel.class, "ServiceCategoryAndType");
        return session.createSelectionQuery("from KnowledgeLevel kl " +
                        "where kl.levelOrdinal = :levelOrdinal", KnowledgeLevel.class)
                .setParameter("levelOrdinal", yearGroupRankInt)
                .setEntityGraph(serviceCategoryAndType, GraphSemantic.FETCH)
                .uniqueResult();
    }

    @NotNull
    public static Set<ServiceProductType> getServiceProductTypeSet(Session session, KnowledgeLevel knowledgeLevel) {
        return new HashSet<>(
                session.createSelectionQuery("from ServiceProductType spt " +
                                "where spt.knowledgeLevel = :knowledgeLevel", ServiceProductType.class)
                        .setParameter("knowledgeLevel", knowledgeLevel)
                        .getResultList()
        );
    }
}
