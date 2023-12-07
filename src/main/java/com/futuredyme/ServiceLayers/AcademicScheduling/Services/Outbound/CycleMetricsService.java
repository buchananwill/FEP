package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;


import com.futuredyme.Data.EducationScheduling.School.BuildTimetableFromDatabase;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.NamedNumberRecord;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CycleMetricsService {

    private final SessionFactory sessionFactory;

    public CycleMetricsService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public AllSubjectsContactTimeDTO getAllSubjectsContactTimeDTO() {
        AllSubjectsContactTimeDTO responseObject = null;


            BuildTimetableFromDatabase preSchedulingAnalysis = new BuildTimetableFromDatabase(sessionFactory);
            responseObject = preSchedulingAnalysis.getFullSchoolSummary();

        return responseObject;
    }

    public NamedNumberRecord getSingleServiceProductCategoryContactTimeBreakdown(String serviceProductCategoryName) {
        NamedNumberRecord responseObject = null;

        BuildTimetableFromDatabase buildTimetableFromDatabase = new BuildTimetableFromDatabase(sessionFactory);
        responseObject = buildTimetableFromDatabase.getSingleSubjectByYearGroupBreakdown(serviceProductCategoryName);

        return responseObject;
    }

    public List<NamedNumberRecord> getAllServiceProductCategoryContactTimeBreakdowns() {
        List<NamedNumberRecord> responseObject = new ArrayList<>();

        BuildTimetableFromDatabase preSchedulingAnalysis = new BuildTimetableFromDatabase(sessionFactory);



        responseObject = preSchedulingAnalysis.getAllYearGroupBreakdowns();

        return responseObject ;
    }

}
