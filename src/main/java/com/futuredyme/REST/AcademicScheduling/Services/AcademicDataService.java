package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.Session;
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

    public static ServiceProductGroup getServiceProductGroup(int serviceProductId) {
        ServiceProductGroup serviceProductGroup;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            serviceProductGroup = session.createSelectionQuery("from ServiceProductGroup as spg " +
                    "where spg.serviceProductId = :levelId", ServiceProductGroup.class)
                    .setParameter("levelId", serviceProductId)
                    .getSingleResult();
        if (serviceProductGroup ==null) {
            serviceProductGroup = new ServiceProductGroup("Year " + serviceProductId);
            session.persist(serviceProductGroup);
            session.flush();
        }
        }
        return serviceProductGroup;
    }
}
