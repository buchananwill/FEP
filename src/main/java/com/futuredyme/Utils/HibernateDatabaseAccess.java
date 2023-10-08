package com.futuredyme.Utils;


import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Education.CurriculumKey;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Course.SpanAllocation;
import com.futuredyme.Data.EducationScheduling.Course.SpanAllocationSize;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Faculty.Department;
import com.futuredyme.Data.Faculty.Faculty;
import com.futuredyme.Data.Party.Role.GroupLeader;
import com.futuredyme.Data.Party.Type.*;
import com.futuredyme.Data.PhysicalAssets.ImmoveableAsset;
import com.futuredyme.Data.PhysicalAssets.Room;
import com.futuredyme.Data.Scheduling.Models.*;
import com.futuredyme.Data.ServiceUsers.FormGroup;
import com.futuredyme.Data.ServiceUsers.YearGroup;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.tool.schema.Action;

import static java.lang.Boolean.TRUE;

public class HibernateDatabaseAccess {
    public static Configuration getSessionFactory() {
        return new Configuration()
                        // Add the annotated classes here
                .addAnnotatedClass(AcademicLevel.class)
                .addAnnotatedClass(AcademicSubject.class)
                .addAnnotatedClass(Curriculum.class)
                .addAnnotatedClass(CurriculumKey.class)
                .addAnnotatedClass(Course.class)
                .addAnnotatedClass(LessonCycle.class)
                .addAnnotatedClass(Department.class)
                .addAnnotatedClass(Faculty.class)
                .addAnnotatedClass(GroupLeader.class)
                .addAnnotatedClass(GroupName.class)
                .addAnnotatedClass(GroupOfParties.class)
                .addAnnotatedClass(Party.class)
                .addAnnotatedClass(Person.class)
                .addAnnotatedClass(PersonName.class)
                .addAnnotatedClass(FormGroup.class)
                .addAnnotatedClass(YearGroup.class)
                .addAnnotatedClass(ImmoveableAsset.class)
                .addAnnotatedClass(Room.class)
                .addAnnotatedClass(SpanAllocation.class)
                .addAnnotatedClass(SpanAllocationSize.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpanKey.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(CycleSubSpan.class)
                .addAnnotatedClass(CombinedCycleSubSpan.class)
                .addAnnotatedClass(Cycle.class)
                        // PostgreSQL
                .setProperty("hibernate.connection.url", "jdbc:postgresql://localhost:5432/future_education_paradigm")
                        // Credentials
                        .setProperty("hibernate.connection.username", System.getenv("DB_USERNAME"))
                        .setProperty("hibernate.connection.password", System.getenv("DB_PASSWORD"))
                        // SQL statement logging
                        .setProperty(AvailableSettings.SHOW_SQL, TRUE.toString())
                        .setProperty(AvailableSettings.FORMAT_SQL, TRUE.toString())
                        .setProperty(AvailableSettings.HIGHLIGHT_SQL, TRUE.toString());
                        // Automatic schema export


    }

    public static SessionFactory getUpdateSession() {
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.ACTION_UPDATE)
                .buildSessionFactory();

    }

    public static SessionFactory getDropAndCreateSession() {
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.SPEC_ACTION_DROP_AND_CREATE)
                .buildSessionFactory();
    }
}
