package com.futuredyme.ServiceLayers.Database.Hibernate;


import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Generic.Data.Calendar.*;
import com.futuredyme.Generic.Data.CarouselScheduling.*;
import com.futuredyme.Generic.Data.Party.*;
import com.futuredyme.Generic.Data.WorkScheduling.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Generic.Data.WorkScheduling.Projects.WorkProject;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTaskInput;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTaskOutput;
import com.futuredyme.Generic.MetaData.PartyRelationships.HierarchicalPartyRelationship;
import com.futuredyme.Generic.MetaData.PartyRelationships.HierarchicalPartyRelationshipType;
import com.futuredyme.Generic.MetaData.PartyRelationships.PartyRelationship;
import com.futuredyme.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Generic.Data.PhysicalAssets.*;
import com.futuredyme.Generic.MetaData.RoleRelationships.HierarchicalPartyRoleRelationship;
import com.futuredyme.Generic.MetaData.RoleRelationships.HierarchicalPartyRoleRelationshipType;
import com.futuredyme.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Generic.Data.Roles.*;
import com.futuredyme.Generic.Data.Models.*;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.DeliveryAllocationSize;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Generic.Data.ServiceScheduling.*;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.Validation.ValidationType;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.Generic.Data.Services.ServiceCategory;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTaskType;
import com.futuredyme.Generic.Data.Services.ServiceProductTypeClosure;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTask;
import com.futuredyme.Generic.Data.WorkScheduling.Projects.TaskSequenceSchema;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.tool.schema.Action;

public class HibernateDatabaseAccess {

    private static final String DATABASE_URL = System.getenv("DB_URL");
    private static final String DATABASE_USERNAME = System.getenv("DB_USERNAME");
    private static final String DATABASE_PASSWORD = System.getenv("DB_PASSWORD");

    public static SessionFactory getUpdateSessionFactory() {
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.ACTION_UPDATE)
                .buildSessionFactory();

    }


    public static Configuration getSessionFactory() {
        return new Configuration()
                // Add the annotated classes here

                .addAnnotatedClass(Asset.class)
                .addAnnotatedClass(AssetClosure.class)
                .addAnnotatedClass(AssetType.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(EventReason.class)
                .addAnnotatedClass(QueueTreeNode.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CarouselGroup.class)
                .addAnnotatedClass(CarouselOrder.class)
                .addAnnotatedClass(CarouselOrderItem.class)
                .addAnnotatedClass(CarouselOption.class)
                .addAnnotatedClass(KnowledgeDomainBandwidthToken.class)
                .addAnnotatedClass(Calendar.class)
                .addAnnotatedClass(CycleSubspan.class)
                .addAnnotatedClass(CycleSubspanGroup.class)
                .addAnnotatedClass(CycleSubspanJoin.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(DeliveryAllocation.class)
                .addAnnotatedClass(ValidationType.class)
                .addAnnotatedClass(DeliveryAllocationSize.class)
                .addAnnotatedClass(Event.class)
                .addAnnotatedClass(EventAttendance.class)
                .addAnnotatedClass(HierarchicalPartyRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRelationshipType.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationshipType.class)
                .addAnnotatedClass(InteractionBasedValidation.class)
                .addAnnotatedClass(KnowledgeDomain.class)
                .addAnnotatedClass(KnowledgeLevel.class)
                .addAnnotatedClass(OutcomeBasedValidation.class)
                .addAnnotatedClass(Party.class)
                .addAnnotatedClass(Organization.class)
                .addAnnotatedClass(OrganizationType.class)
                .addAnnotatedClass(PartyProxy.class)
                .addAnnotatedClass(PartyRelationship.class)
                .addAnnotatedClass(PartyRelationshipType.class)
                .addAnnotatedClass(PartyRoleRelationship.class)
                .addAnnotatedClass(Person.class)
                .addAnnotatedClass(PersonName.class)
                .addAnnotatedClass(PersonNameJoin.class)
                .addAnnotatedClass(ProviderRole.class)
                .addAnnotatedClass(ProviderAvailability.class)
                .addAnnotatedClass(PartyRole.class)
                .addAnnotatedClass(Role.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(ServiceCategory.class)
                .addAnnotatedClass(WorkProjectSeries.class)
                .addAnnotatedClass(WorkProjectSeriesEnrollment.class)
                .addAnnotatedClass(WorkProjectSeriesMetric.class)
                .addAnnotatedClass(WorkProjectSeriesNodeLink.class)
                .addAnnotatedClass(WorkTaskSeriesUnitEnrollment.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(WorkProjectSeriesSchema.class)
                .addAnnotatedClass(WorkTaskSeriesUnit.class)
                .addAnnotatedClass(WorkTaskSeriesUnitPurchase.class)
                .addAnnotatedClass(WorkProjectSeriesPurchase.class)
                .addAnnotatedClass(WorkTaskType.class)
                .addAnnotatedClass(ServiceProductTypeClosure.class)
                .addAnnotatedClass(ServiceRequirement.class)
                .addAnnotatedClass(ServiceCompetency.class)
                .addAnnotatedClass(Schedule.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(UserRole.class)


                .addAnnotatedClass(WorkProject.class)
                .addAnnotatedClass(TaskSequenceSchema.class)
                .addAnnotatedClass(TaskSequenceSchemaItem.class)
                .addAnnotatedClass(WorkTask.class)
                .addAnnotatedClass(WorkTaskInput.class)
                .addAnnotatedClass(WorkTaskOutput.class)
                .addAnnotatedClass(WorkTaskType.class)
                // PostgreSQL
                .setProperty("hibernate.connection.url", DATABASE_URL)
                // Credentials
                .setProperty("hibernate.connection.username", DATABASE_USERNAME)
                .setProperty("hibernate.connection.password", DATABASE_PASSWORD);
                // SQL statement logging
//                .setProperty(AvailableSettings.SHOW_SQL, TRUE.toString())
//                .setProperty(AvailableSettings.FORMAT_SQL, TRUE.toString())
//                .setProperty(AvailableSettings.HIGHLIGHT_SQL, TRUE.toString());
        // Automatic schema export


    }

    public static SessionFactory getDropAndCreateSession() {
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.SPEC_ACTION_DROP_AND_CREATE)
                .buildSessionFactory();
    }
}
