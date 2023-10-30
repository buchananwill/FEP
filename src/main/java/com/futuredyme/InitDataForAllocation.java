package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Sandbox.GenerateStudentBodyWithElectives;
import com.futuredyme.Sandbox.JuddCoursePresets;
import com.futuredyme.Sandbox.JuddTimetableConstants;
import com.futuredyme.Data.HibernateSupabaseAccess;
import com.futuredyme.Sandbox.JuddVenueAssetCreation;
import org.hibernate.Session;

public class InitDataForAllocation {
    public static void main(String[] args) {
        JuddCoursePresets.main(new String[1]);
        GenerateStudentBodyWithElectives.main(new String[1]);
        JuddTimetableConstants.main(new String[1]);
        JuddVenueAssetCreation.main(new String[1]);

        Session session = HibernateSupabaseAccess.getUpdateSessionFactory().openSession();
        session.beginTransaction();
        for (int i = 9; i < 14 ; i++) {
            ElectiveCarouselOptimisation.initialiseAndPersistCarousels(session, i);
        }
        session.flush();
        session.close();
    }
}
