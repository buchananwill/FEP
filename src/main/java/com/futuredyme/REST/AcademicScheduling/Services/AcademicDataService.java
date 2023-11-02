package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.HibernateDatabaseAccess;

import org.hibernate.Session;
import org.hibernate.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcademicDataService {
    public static List<ServiceProductCycleSchema> getCourses() {
        List<ServiceProductCycleSchema> cours;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            cours = session.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
        }
        return cours;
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


}
