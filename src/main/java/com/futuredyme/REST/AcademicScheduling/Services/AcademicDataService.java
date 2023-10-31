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
}
