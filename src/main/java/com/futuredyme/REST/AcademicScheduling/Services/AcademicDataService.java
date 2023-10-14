package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcademicDataService {
    public static List<Course> getCourses() {
        List<Course> courses;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            courses = session.createSelectionQuery("from Course ", Course.class).getResultList();
        }
        return courses;
    }

    public static AcademicLevel getLevel(int levelId) {
        AcademicLevel academicLevel;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            academicLevel = session.createSelectionQuery("from AcademicLevel as al " +
                    "where al.academicLevelId = :levelId", AcademicLevel.class)
                    .setParameter("levelId", levelId)
                    .getSingleResult();
        if (academicLevel==null) {
            academicLevel = new AcademicLevel("Year " + levelId, levelId);
            session.persist(academicLevel);
            session.flush();
        }
        }
        return academicLevel;
    }
}
