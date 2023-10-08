package com.futuredyme.Process;

import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Utils.HibernateInitDatabase;
import com.futuredyme.Utils.HibernateUpdateDatabase;
import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.*;

public class RestoreSession {

    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    /**
     * General Notes On Current Allocation Workflow:
     * 1. Creation of timetable framework.
     * 2. Manual designation of fixed cycles (e.g. Games)
     * 3. Allocation of AcademicSubjects or Courses designated as part of an intersecting box.
     * 4. Allocation of remaining courses.
     */

    public static void main(String[] args) {

        UISetup.initLAF();
        SessionFactory sessionFactory = HibernateUpdateDatabase.getSessionFactory();

        Session session = sessionFactory.openSession();

        List<LessonCycle> lessonCycleList = session.createSelectionQuery("from LessonCycle", LessonCycle.class)
                .setHibernateFlushMode(FlushMode.MANUAL)
                .getResultList();


        int counter = 0;
        while (counter < 508) {
            while (lessonCycleList.size() <= counter) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            LessonCycle lessonCycle = lessonCycleList.get(counter);
            System.out.println(lessonCycle);
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            counter++;
        }

//        List<SingleLayerCycleBox> singleLayerCycleBoxList = cycleBoxRegistry.getPersonBoxesMap().values().stream().toList();

//        GUITest GUITestFrame = new GUITest(juddCycleConstants, singleLayerCycleBoxList, cycleRegistry);



        session.close();
    }


}
