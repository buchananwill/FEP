package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HibernateDatabaseAccess;

import com.futuredyme.REST.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcademicDataService {
    public static List<ServiceProductCycleSchema> getCourses() {
        List<ServiceProductCycleSchema> course;
        try (SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory(); Session session = updateSessionFactory.openSession()) {
            course = session.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
        }
        return course;
    }

    public static ServiceProductGroup getServiceProductGroup(Session session, int serviceProductId) {
        ServiceProductGroup serviceProductGroup = null;
        try  {
            serviceProductGroup = session.createSelectionQuery("from ServiceProductGroup as spg " +
                    "where spg.groupName like :levelId", ServiceProductGroup.class)
                    .setParameter("levelId", "%" + serviceProductId + "%")
                    .getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return serviceProductGroup;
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
