package com.futuredyme.ServiceLayers.Hibernate;


import com.futuredyme.Data.Generic.Roles.Asset.AssetRole;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleType;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleTypeClosure;
import com.futuredyme.Data.Generic.Roles.Asset.WorkTaskAssetRole;
import com.futuredyme.Data.Generic.Roles.Party.*;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Calendar.*;
import com.futuredyme.Data.Generic.CarouselScheduling.*;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.*;
import com.futuredyme.Data.Generic.MetaData.Relationships.ForceGraphAttributes;
import com.futuredyme.Data.Generic.MetaData.Types.OrganizationTypeClosure;
import com.futuredyme.Data.Generic.Party.*;
import com.futuredyme.Data.Generic.Physical.Asset.*;
import com.futuredyme.Data.Generic.Physical.AttachmentProperties;
import com.futuredyme.Data.Generic.Physical.Commodity.Commodity;
import com.futuredyme.Data.Generic.Physical.Commodity.CommodityType;
import com.futuredyme.Data.Generic.Physical.Commodity.CommodityTypeClosure;
import com.futuredyme.Data.Generic.Physical.Commodity.CommodityTypeGraph;
import com.futuredyme.Data.Generic.Physical.Component.*;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponent;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponentAttachment;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponentState;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponentStateDependency;
import com.futuredyme.Data.Generic.Physical.State.Transformation;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import com.futuredyme.Data.Generic.Physical.Product.*;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesPurchase;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitPurchase;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.WorkProject;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.*;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Time.*;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.ValidationType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.TaskSequenceSchema;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.tool.schema.Action;

import static java.lang.Boolean.TRUE;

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
                .addAnnotatedClass(AssetComponent.class)
                .addAnnotatedClass(AssetComponentClosure.class)
                .addAnnotatedClass(AttachmentProperties.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(AssetRoleTypeClosure.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(EventReason.class)
                .addAnnotatedClass(QueueTreeNode.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CarouselGroup.class)
                .addAnnotatedClass(CarouselOrder.class)
                .addAnnotatedClass(CarouselOrderItem.class)
                .addAnnotatedClass(CarouselOption.class)
                .addAnnotatedClass(Calendar.class)
                .addAnnotatedClass(Commodity.class)
                .addAnnotatedClass(CommodityType.class)
                .addAnnotatedClass(CommodityTypeClosure.class)
                .addAnnotatedClass(CommodityTypeGraph.class)
                .addAnnotatedClass(Component.class)
                .addAnnotatedClass(ComponentType.class)
                .addAnnotatedClass(ComponentTypeClosure.class)
                .addAnnotatedClass(ComponentTypeGraph.class)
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
                .addAnnotatedClass(ProviderAvailability.class)
                .addAnnotatedClass(Product.class)
                .addAnnotatedClass(ProductClosure.class)
                .addAnnotatedClass(ProductComponent.class)
                .addAnnotatedClass(ProductComponentState.class)
                .addAnnotatedClass(ProductComponentStateDependency.class)
                .addAnnotatedClass(ProductComponentAttachment.class)
                .addAnnotatedClass(ProductType.class)
                .addAnnotatedClass(Organization.class)
                .addAnnotatedClass(OrganizationRelationship.class)
                .addAnnotatedClass(OrganizationType.class)
                .addAnnotatedClass(OrganizationTypeClosure.class)

                .addAnnotatedClass(Role.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(ServiceCategory.class)
                .addAnnotatedClass(WorkProjectSeries.class)
                .addAnnotatedClass(WorkSeriesBundleDelivery.class)
                .addAnnotatedClass(WorkSeriesBundleDelivery.class)
                .addAnnotatedClass(WorkSeriesBundleItem.class)
                .addAnnotatedClass(WorkSeriesSchemaBundle.class)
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
                .addAnnotatedClass(WorkTaskTypeClosure.class)
                .addAnnotatedClass(ServiceRequirement.class)
                .addAnnotatedClass(ServiceCompetency.class)
                .addAnnotatedClass(Schedule.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(UserRole.class)
                .addAnnotatedClass(WorkProject.class)
                .addAnnotatedClass(TaskSequenceSchema.class)
                .addAnnotatedClass(TaskSequenceSchemaItem.class)
                .addAnnotatedClass(Transformation.class)
                .addAnnotatedClass(WorkTask.class)
                .addAnnotatedClass(WorkTaskAssetRole.class)

                .addAnnotatedClass(WorkTaskInput.class)
                .addAnnotatedClass(WorkTaskOutput.class)
                .addAnnotatedClass(WorkTaskType.class)
                .addAnnotatedClass(WorkTaskUtilization.class)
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
                .setProperty(AvailableSettings.DEFAULT_SCHEMA, "public")
                .buildSessionFactory();
    }
}
