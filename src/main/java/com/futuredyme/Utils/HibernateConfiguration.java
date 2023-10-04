package com.futuredyme.Utils;


import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Education.CurriculumKey;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Course.SpanAllocation;
import com.futuredyme.Data.EducationScheduling.Course.SpanAllocationSize;
import com.futuredyme.Data.Party.Individual.Person;
import com.futuredyme.Data.Party.Individual.PersonName;
import com.futuredyme.Data.Scheduling.Models.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.tool.schema.Action;

import static java.lang.Boolean.TRUE;

public class HibernateConfiguration {
    public static SessionFactory getSessionFactory() {
        return new Configuration()
                        // Add the annotated classes here
                .addAnnotatedClass(AcademicLevel.class)
                .addAnnotatedClass(AcademicSubject.class)
                .addAnnotatedClass(Curriculum.class)
                .addAnnotatedClass(CurriculumKey.class)
                .addAnnotatedClass(Course.class)
                .addAnnotatedClass(SpanAllocation.class)
                .addAnnotatedClass(SpanAllocationSize.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpanKey.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(CycleTimeSpan.class)
                .addAnnotatedClass(CombinedCycleTimeSpan.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(PersonName.class)
                .addAnnotatedClass(Person.class)
                        // PostgreSQL
                .setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                .setProperty("hibernate.connection.url", "jdbc:postgresql://localhost:5432/future_education_paradigm")
                        // Credentials
                        .setProperty("hibernate.connection.username", "postgres")
                        .setProperty("hibernate.connection.password", "pbl1mbl3S")
                        // Automatic schema export
                        .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION,
                                Action.SPEC_ACTION_DROP_AND_CREATE)
                        // SQL statement logging
                        .setProperty(AvailableSettings.SHOW_SQL, TRUE.toString())
                        .setProperty(AvailableSettings.FORMAT_SQL, TRUE.toString())
                        .setProperty(AvailableSettings.HIGHLIGHT_SQL, TRUE.toString())
                        // Create a new SessionFactory
                        .buildSessionFactory();
    }
}
