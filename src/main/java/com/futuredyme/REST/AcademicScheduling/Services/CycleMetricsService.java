package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.DataAnalysis.PreSchedulingAnalysis;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.NamedNumberRecord;
import org.hibernate.Session;

public class CycleMetricsService {
    public static AllSubjectsContactTimeDTO getAllSubjectsContactTimeDTO() {
        AllSubjectsContactTimeDTO responseObject = null;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            PreSchedulingAnalysis preSchedulingAnalysis = new PreSchedulingAnalysis(session);
            responseObject = preSchedulingAnalysis.getFullSchoolSummary(session);
        }
        return responseObject;
    }

    public static NamedNumberRecord getContactTimePerYearGroupByServiceProductCategory(String serviceProductCategoryName) {
        NamedNumberRecord responseObject = null;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            PreSchedulingAnalysis preSchedulingAnalysis = new PreSchedulingAnalysis(session);
            responseObject = preSchedulingAnalysis.getSingleSubjectByYearGroupBreakdown(serviceProductCategoryName);
        }
        return responseObject;
    }

}
