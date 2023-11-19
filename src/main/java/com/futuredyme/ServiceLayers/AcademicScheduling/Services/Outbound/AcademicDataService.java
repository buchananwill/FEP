package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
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

    public static ServiceCategory getYearGroupProductCategory(Session session, int academicYearGroupInteger) {

        ServiceCategory yearGroupProductCategory = null;
        try  {
            yearGroupProductCategory = session.createSelectionQuery("from ServiceCategory as spc " +
                    "where spc.serviceProductCategoryType.name = :yearGroupCategoryType " +
                            "and spc.name like :academicYearInt", ServiceCategory.class)
                    .setParameter("yearGroupCategoryType", AcademicTypes.ACADEMIC_YEAR_NAME)
                    .setParameter("academicYearInt", "%" + academicYearGroupInteger + "%")
                    .getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return yearGroupProductCategory;
    }

    public static ServiceCategory getServiceProductCategory(Session session, String serviceProductCategoryName) {
        return session.createSelectionQuery("from ServiceCategory spc " +
                "where spc.name = :serviceProductCategoryName" , ServiceCategory.class)
                .setParameter("serviceProductCategoryName", serviceProductCategoryName)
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


    public static List<ProviderPartyRole> getPersonProvidersForCategory(Session openSession, ServiceCategory key) {
        return openSession.createSelectionQuery("from ProviderPartyRole ppr " +
                        "join fetch ppr.partyAssignedToRole " +
                "where ppr.providerRoleType.serviceProductCategory = :categoryKey", ProviderPartyRole.class)
                .setParameter("categoryKey", key)
                .getResultList()
                .stream().filter(ppr -> ppr.getPartyAssignedToRole() instanceof Person).toList();
    }

    public static ServiceCategory getServiceCategory(Integer yearGroupRankInt, Session session) {
        RootGraph<ServiceCategory> serviceCategoryAndType = session.createEntityGraph(ServiceCategory.class, "ServiceCategoryAndType");
        return session.createSelectionQuery("from ServiceCategory sc " +
                        "join fetch ServiceCategoryType sct on sct = sc.serviceCategoryType " +
                        "where sct.name = :academicYear " +
                        "and sc.name like :yearGroupStr", ServiceCategory.class)
                .setParameter("academicYear", AcademicTypes.ACADEMIC_YEAR_NAME)
                .setParameter("yearGroupStr", "%" + yearGroupRankInt + "%")
                .setEntityGraph(serviceCategoryAndType, GraphSemantic.FETCH)
                .uniqueResult();
    }

    @NotNull
    public static Set<ServiceProductType> getServiceProductTypeSet(Session session, ServiceCategory serviceCategory) {
        return new HashSet<>(
                session.createSelectionQuery("from ServiceProductType spt " +
                                "where spt.serviceCategory = :serviceCat", ServiceProductType.class)
                        .setParameter("serviceCat", serviceCategory)
                        .getResultList()
        );
    }
}
