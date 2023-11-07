package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.DataAnalysis.PreSchedulingAnalysis;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.NamedNumberRecord;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;

public class CycleMetricsService {
    public static AllSubjectsContactTimeDTO getAllSubjectsContactTimeDTO() {
        AllSubjectsContactTimeDTO responseObject = null;
        try (SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory(); Session session = updateSessionFactory.openSession()) {
            PreSchedulingAnalysis preSchedulingAnalysis = new PreSchedulingAnalysis(session);
            responseObject = preSchedulingAnalysis.getFullSchoolSummary(session);
        }
        return responseObject;
    }

    public static NamedNumberRecord getSingleServiceProductCategoryContactTimeBreakdown(String serviceProductCategoryName) {
        NamedNumberRecord responseObject = null;
        try (SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory(); Session session = updateSessionFactory.openSession()){
            PreSchedulingAnalysis preSchedulingAnalysis = new PreSchedulingAnalysis(session);
            responseObject = preSchedulingAnalysis.getSingleSubjectByYearGroupBreakdown(serviceProductCategoryName);
        }
        return responseObject;
    }

    public static List<NamedNumberRecord> getAllServiceProductCategoryContactTimeBreakdowns() {
        List<NamedNumberRecord> responseObject = new ArrayList<>();
        try (SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory(); Session session = updateSessionFactory.openSession()) {
            PreSchedulingAnalysis preSchedulingAnalysis = new PreSchedulingAnalysis(session);
            List<ServiceProductCategory> serviceProductCategories = session.createSelectionQuery("from ServiceProductCategory spc " +
                            "where spc.id > :fromIndex", ServiceProductCategory.class)
                    .setParameter("fromIndex", 50)
                    .getResultList();
            serviceProductCategories.forEach(serviceProductCategory -> {
                if (serviceProductCategory != null && serviceProductCategory.getName() != null)
                    responseObject.add(preSchedulingAnalysis.getSingleSubjectByYearGroupBreakdown(serviceProductCategory.getName()));
            });
        }
        return responseObject;
    }

}
