package com.futuredyme.ServiceLayers.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcademicDataService {

    private  final SessionFactory sessionFactory;

    public AcademicDataService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ServiceProductCycleSchema> getCourses() {
        List<ServiceProductCycleSchema> course;
        try (Session session = sessionFactory.openSession()) {
            course = session.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
        }
        return course;
    }

    public static ServiceProductCategory getYearGroupProductCategory(Session session, int academicYearGroupInteger) {

        ServiceProductCategory yearGroupProductCategory = null;
        try  {
            yearGroupProductCategory = session.createSelectionQuery("from ServiceProductCategory as spc " +
                    "where spc.serviceProductCategoryType.name = :yearGroupCategoryType " +
                            "and spc.name like :academicYearInt", ServiceProductCategory.class)
                    .setParameter("yearGroupCategoryType", AcademicTypes.ACADEMIC_YEAR_NAME)
                    .setParameter("academicYearInt", "%" + academicYearGroupInteger + "%")
                    .getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return yearGroupProductCategory;
    }

    public static ServiceProductCategory getServiceProductCategory(Session session, String serviceProductCategoryName) {
        return session.createSelectionQuery("from ServiceProductCategory spc " +
                "where spc.name = :serviceProductCategoryName" , ServiceProductCategory.class)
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


    public static List<ProviderPartyRole> getPersonProvidersForCategory(Session openSession, ServiceProductCategory key) {
        return openSession.createSelectionQuery("from ProviderPartyRole ppr " +
                "where ppr.partyRoleType.serviceProductCategory = :categoryKey", ProviderPartyRole.class)
                .setParameter("categoryKey", key)
                .getResultList()
                .stream().filter(ppr -> ppr.getPartyAssignedToRole() instanceof Person).toList();
    }
}
