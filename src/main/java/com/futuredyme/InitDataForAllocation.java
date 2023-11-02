package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class InitDataForAllocation {
    public static void main(String[] args) {
        JuddCoursePresets.main(new String[1]);
        GenerateStudentBodyWithElectives.main(new String[1]);
        JuddTimetableConstants.main(new String[1]);
        JuddVenueAssetCreation.main(new String[1]);

        Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        for (int i = 9; i < 14 ; i++) {
            ElectiveCarouselOptimisation.initialiseAndPersistCarousels(session, i);
        }
        transaction.commit();
        session.flush();
        session.close();

        try (Session nextSession = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            Transaction nextTransaction = nextSession.beginTransaction();
            CoursePresets coursePresets = new JuddCoursePresetsFromDatabase(nextSession);
            RandomTeachers.init(nextSession, coursePresets);
            nextTransaction.commit();
            session.flush();
        }

    }
}
