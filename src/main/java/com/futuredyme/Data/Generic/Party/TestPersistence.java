package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Groups.Department;
import com.futuredyme.Data.Specific.Groups.Faculty;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Generic.Party.Type.PersonName;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class TestPersistence {
    public static void main(String[] args) {
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);
        List<CombinedCycleSubSpan> lessonsAllSizes = timetableQuery.getLessonsAllSizes().stream().toList();
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets();
        List<Course> courseList = new ArrayList<>(juddCoursePresets.getAllCourses());

        List<Department> juddPresetDepartments = RandomTeachers.getJuddPresetDepartments(juddCoursePresets);
        Faculty juddFaculty = new Faculty();
            Set<Department> departmentSet = juddFaculty.getDepartments();
                    departmentSet.addAll(juddPresetDepartments);
        juddFaculty.setDepartments(departmentSet);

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

        SessionFactory sessionFactory = HibernateDatabaseAccess.getDropAndCreateSession();

//        Session session = sessionFactory.openSession();

        sessionFactory.inTransaction(session -> {
//            session.persist("Judd Timetable", juddCycleConstants);
//            persistEntitySource(session, courseList);
//            persistEntitySource(session, people);
//            persistEntitySource(session, juddPresetDepartments);
            session.persist(juddFaculty);
            session.flush();

        });


    }

    public static void persistEntitySource(Session session, List<?> listOfEntities) {
        for (Object element : listOfEntities) {
            session.persist(element);
        }
    }
    public static void mergeEntitySource(Session session, List<?> listOfEntities) {
        for (Object element : listOfEntities) {
            session.merge(element);
        }
    }
}
