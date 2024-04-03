package com.futuredyme.ServiceLayers.Hibernate;


import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Calendar.*;
import com.futuredyme.Data.Generic.CarouselScheduling.*;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.*;
import com.futuredyme.Data.Generic.MetaData.Relationships.ForceGraphAttributes;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Party.OrganizationTypeClosure;
import com.futuredyme.Data.Generic.Party.*;
import com.futuredyme.Data.Generic.Physical.Asset.*;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.Data.Generic.Physical.Product.ProductClosure;
import com.futuredyme.Data.Generic.Physical.Product.ProductType;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRole;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleType;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleTypeClosure;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Generic.Roles.Party.*;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeClosure;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRoleTypeClosure;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.TaskSequenceSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.WorkProject;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.*;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskTypeAssetRoleTypeRequirement;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskTypeClosure;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskTypeProviderRoleTypeRequirement;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Data.Generic.Time.*;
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
                .addAnnotatedClass(AssetTypeClosure.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(AssetRoleTypeClosure.class)
                .addAnnotatedClass(AssetRoleTypeWorkTaskTypeSuitability.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(EventReason.class)
                .addAnnotatedClass(QueueTreeNode.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CarouselGroup.class)
                .addAnnotatedClass(CarouselOrder.class)
                .addAnnotatedClass(CarouselOrderItem.class)
                .addAnnotatedClass(CarouselOption.class)
                .addAnnotatedClass(CarouselGroupOption.class)
                .addAnnotatedClass(Calendar.class)
                .addAnnotatedClass(CycleSubspan.class)
                .addAnnotatedClass(CycleSubspanGroup.class)
                .addAnnotatedClass(CycleSubspanJoin.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(DeliveryAllocation.class)
                .addAnnotatedClass(ValidationType.class)
                .addAnnotatedClass(Event.class)
                .addAnnotatedClass(EventAttendance.class)
                .addAnnotatedClass(ForceGraphAttributes.class)
                .addAnnotatedClass(InteractionBasedValidation.class)
                .addAnnotatedClass(IntegerScalarProduct.class)
                .addAnnotatedClass(KnowledgeDomain.class)
                .addAnnotatedClass(KnowledgeLevel.class)
                .addAnnotatedClass(WorkTaskTypeBandwidthToken.class)
                .addAnnotatedClass(OutcomeBasedValidation.class)
                .addAnnotatedClass(Party.class)
                .addAnnotatedClass(PartyGraph.class)
                .addAnnotatedClass(PartyNode.class)
                .addAnnotatedClass(PartyProxy.class)
                .addAnnotatedClass(PartyRole.class)
                .addAnnotatedClass(PartyRelationship.class)
                .addAnnotatedClass(PartyRelationshipType.class)
                .addAnnotatedClass(PartyRoleRelationship.class)
                .addAnnotatedClass(Vector.class)
                .addAnnotatedClass(Person.class)
                .addAnnotatedClass(PersonName.class)
                .addAnnotatedClass(PersonNameJoin.class)
                .addAnnotatedClass(ProviderRole.class)
                .addAnnotatedClass(ProviderRoleType.class)
                .addAnnotatedClass(ProviderRoleTypeClosure.class)
                .addAnnotatedClass(ProviderRoleAvailability.class)
                .addAnnotatedClass(Product.class)
                .addAnnotatedClass(ProductClosure.class)
                .addAnnotatedClass(ProductType.class)
                .addAnnotatedClass(Organization.class)
                .addAnnotatedClass(OrganizationRelationship.class)
                .addAnnotatedClass(OrganizationType.class)
                .addAnnotatedClass(OrganizationTypeClosure.class)
                .addAnnotatedClass(Role.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(ServiceCategory.class)
                .addAnnotatedClass(WorkProjectSeries.class)
                .addAnnotatedClass(WorkSeriesBundleAssignment.class)
                .addAnnotatedClass(WorkSeriesBundleAssignment.class)
                .addAnnotatedClass(WorkSeriesBundleItem.class)
                .addAnnotatedClass(WorkSeriesSchemaBundle.class)
                .addAnnotatedClass(WorkProjectSeriesEnrollment.class)
                .addAnnotatedClass(WorkProjectSeriesMetric.class)
                .addAnnotatedClass(WorkProjectSeriesNodeLink.class)
                .addAnnotatedClass(WorkTaskSeriesUnitEnrollment.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(WorkProjectSeriesSchema.class)
                .addAnnotatedClass(WorkTaskSeriesUnit.class)
                .addAnnotatedClass(WorkTaskType.class)
                .addAnnotatedClass(WorkTaskTypeClosure.class)
                .addAnnotatedClass(WorkTaskTypeAssetRoleTypeRequirement.class)
                .addAnnotatedClass(WorkTaskTypeProviderRoleTypeRequirement.class)
                .addAnnotatedClass(ProviderRoleTypeWorkTaskTypeSuitability.class)
                .addAnnotatedClass(Schedule.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(UserRole.class)
                .addAnnotatedClass(UserRoleType.class)
                .addAnnotatedClass(UserRoleTypeClosure.class)
                .addAnnotatedClass(WorkProject.class)
                .addAnnotatedClass(TaskSequenceSchema.class)
                .addAnnotatedClass(TaskSequenceSchemaItem.class)
                .addAnnotatedClass(WorkTask.class)
                .addAnnotatedClass(WorkTaskUtilization.class)
                // PostgreSQL
                .setProperty("hibernate.connection.url", DATABASE_URL)
                // Credentials
                .setProperty("hibernate.connection.username", DATABASE_USERNAME)
                .setProperty("hibernate.connection.password", DATABASE_PASSWORD);



    }

    public static SessionFactory getDropAndCreateSession() {
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.SPEC_ACTION_DROP_AND_CREATE)
                .setProperty(AvailableSettings.DEFAULT_SCHEMA, "public")
                .buildSessionFactory();
    }
}
