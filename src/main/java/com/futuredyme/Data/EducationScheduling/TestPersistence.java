package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Party.Individual.Person;
import com.futuredyme.Data.Party.Individual.PersonName;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;
import com.futuredyme.Data.Scheduling.Models.Cycle;
import com.futuredyme.Sandbox.JuddCoursePresets;
import com.futuredyme.Sandbox.JuddTimetableConstants;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.Utils.HibernateConfiguration;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.*;

public class TestPersistence {
    public static void main(String[] args) {
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);
        List<CombinedCycleTimeSpan> lessonsAllSizes = timetableQuery.getLessonsAllSizes().stream().toList();
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets();
        List<Course> courseList = new ArrayList<>(juddCoursePresets.getAllCourses());

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        List<Person> people = new ArrayList<>();

        for (int i = 0; i < 50; i++) {
            String[] names = Utils.splitNames(randomNameGenerator.getNextName());
            people.add(new Person(names[0], names[1]));
        }
        for (int i = 0; i < 50; i++) {
            String[] middleNames = Utils.splitNames(randomNameGenerator.getNextName());
            List<PersonName> list = Arrays.stream(middleNames).map(PersonName.Factory::computeIfAbsent).toList();
            people.get(i).setMiddleNames(list);
        }

        SessionFactory sessionFactory = HibernateConfiguration.getSessionFactory();

//        Session session = sessionFactory.openSession();

        sessionFactory.inTransaction(session -> {
            session.persist("Judd Timetable", juddCycleConstants);
            persistEntitySource(session, courseList);
            session.flush();

        });


    }

    private static void persistEntitySource(Session session, List<?> listOfEntities) {
        for (Object element : listOfEntities) {
            session.persist(element);
        }
    }
}
