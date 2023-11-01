package com.futuredyme.Data.Generic.PhysicalEntities;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Sandbox.DepartmentDTO;
import com.futuredyme.Sandbox.JuddCoursePresets;
import com.futuredyme.Sandbox.JuddTimetableConstants;
import com.futuredyme.Sandbox.RandomTeachers;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.futuredyme.Sandbox.RandomTeachers.DIVISION;
import static com.futuredyme.Sandbox.RandomTeachers.FACULTY_GROUP_NAME;

public class TestPersistence {
    public static void main(String[] args) {
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);
        List<CombinedCycleSubSpan> lessonsAllSizes = timetableQuery.getLessonsAllSizes().stream().toList();
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets();
        List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>(juddCoursePresets.getAllCourses());

        List<DepartmentDTO> juddPresetDepartments = RandomTeachers.getJuddPresetDepartments(juddCoursePresets);
        PartyGroup juddFaculty = new PartyGroup().setPartyGroupType(DIVISION).setName(FACULTY_GROUP_NAME);
        Set<Party> departmentSet = juddFaculty.getMembersOfGroup();



        SessionFactory sessionFactory = HibernateDatabaseAccess.getDropAndCreateSession();

        sessionFactory.inTransaction(session -> {
            juddPresetDepartments.forEach(departmentDTO -> {
               persistEntitySource(session, departmentDTO.getEmploymentRelationships());
               persistEntitySource(session, departmentDTO.getTeachers());
               persistEntitySource(session, departmentDTO.getPartyRoles());
               session.persist(departmentDTO.getDepartment());
            });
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
