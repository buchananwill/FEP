package com.futuredyme.Data;


import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Course.SpanAllocation;
import com.futuredyme.Data.EducationScheduling.Course.SpanAllocationSize;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.Generic.ConceptualEntities.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Role.ContextualRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Role.Transactional.GroupLeader;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.*;
import com.futuredyme.Data.Generic.Scheduling.Models.*;
import com.futuredyme.Data.Specific.Education.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Specific.Education.ElectiveKey;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.Department;
import com.futuredyme.Data.Specific.Groups.Faculty;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.tool.schema.Action;

import static java.lang.Boolean.TRUE;

public class HibernateSupabaseAccess {

    private static final String DATABASE_URL = System.getenv("DB_URL");
    private static final String DATABASE_USERNAME = System.getenv("DB_USERNAME");
    private static final String DATABASE_PASSWORD = System.getenv("DB_PASSWORD");

    public static SessionFactory getUpdateSessionFactory() {
        return HibernateSupabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.ACTION_UPDATE)
                .buildSessionFactory();

    }

    public static Configuration getSessionFactory() {
        return new Configuration()
                        // Add the annotated classes here
                .addAnnotatedClass(Asset.class)
                .addAnnotatedClass(AssetConsumptionRecord.class)
                .addAnnotatedClass(AssetGroup.class)
                .addAnnotatedClass(AssetGroupType.class)
                .addAnnotatedClass(AssetType.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(ServiceProductBasis.class)
                .addAnnotatedClass(ServiceProductBasisType.class)
                .addAnnotatedClass(ConsumptionUnit.class)
                .addAnnotatedClass(ContextualRole.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CycleSubSpan.class)
                .addAnnotatedClass(CombinedCycleSubSpan.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(Department.class)
                .addAnnotatedClass(ServiceProductCycleOrderItem.class)
                .addAnnotatedClass(ElectiveKey.class)
                .addAnnotatedClass(ElectiveRanking.class)
                .addAnnotatedClass(Faculty.class)
                .addAnnotatedClass(GroupLeader.class)
                .addAnnotatedClass(GroupName.class)
                .addAnnotatedClass(LessonCycle.class)
                .addAnnotatedClass(Party.class)
                .addAnnotatedClass(PartyGroup.class)
                .addAnnotatedClass(PartyGroupType.class)
                .addAnnotatedClass(PartyRole.class)
                .addAnnotatedClass(PartyRoleType.class)
                .addAnnotatedClass(Person.class)
                .addAnnotatedClass(PersonName.class)
                .addAnnotatedClass(ServiceProduct.class)
                .addAnnotatedClass(ServiceProductType.class)
                .addAnnotatedClass(ServiceProductCycleSchema.class)
                .addAnnotatedClass(ServiceProductDelivery.class)
                .addAnnotatedClass(ServiceProductGroupType.class)
                .addAnnotatedClass(ServiceProductGroup.class)
                .addAnnotatedClass(SpanAllocation.class)
                .addAnnotatedClass(SpanAllocationSize.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpanKey.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(Utilization.class)
                .addAnnotatedClass(UtilizationType.class)
                        // PostgreSQL
                .setProperty("hibernate.connection.url", DATABASE_URL)
                        // Credentials
                        .setProperty("hibernate.connection.username", DATABASE_USERNAME)
                        .setProperty("hibernate.connection.password", DATABASE_PASSWORD)
                        // SQL statement logging
                        .setProperty(AvailableSettings.SHOW_SQL, TRUE.toString())
                        .setProperty(AvailableSettings.FORMAT_SQL, TRUE.toString())
                        .setProperty(AvailableSettings.HIGHLIGHT_SQL, TRUE.toString());
                        // Automatic schema export


    }

    public static SessionFactory getDropAndCreateSession() {
        return HibernateSupabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.SPEC_ACTION_DROP_AND_CREATE)
                .buildSessionFactory();
    }
}
