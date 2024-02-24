package com.futuredyme.ServiceLayers.Database.Hibernate;


import com.futuredyme.Data.Domain.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Calendar.*;
import com.futuredyme.Data.Generic.CarouselScheduling.*;
import com.futuredyme.Data.Generic.MetaData.Relationships.ForceGraphAttributes;
import com.futuredyme.Data.Generic.MetaData.Relationships.GraphType;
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
import com.futuredyme.Data.Generic.WorkScheduling.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Data.Generic.WorkScheduling.Projects.WorkProject;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskInput;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskOutput;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.HierarchicalPartyRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.HierarchicalPartyRelationshipType;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.HierarchicalPartyRoleRelationship;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.HierarchicalPartyRoleRelationshipType;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Roles.*;
import com.futuredyme.Data.Generic.Time.*;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.DeliveryAllocationSize;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.*;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.ValidationType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.ServiceProductTypeClosure;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTask;
import com.futuredyme.Data.Generic.WorkScheduling.Projects.TaskSequenceSchema;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.SchemaToolingSettings;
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
                .addAnnotatedClass(AssetComponent.class)
                .addAnnotatedClass(AssetComponentClosure.class)
                .addAnnotatedClass(AttachmentProperties.class)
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
                .addAnnotatedClass(DeliveryAllocationSize.class)
                .addAnnotatedClass(Event.class)
                .addAnnotatedClass(EventAttendance.class)
                .addAnnotatedClass(ForceGraphAttributes.class)
                .addAnnotatedClass(GraphType.class)
                .addAnnotatedClass(HierarchicalPartyRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRelationshipType.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationshipType.class)
                .addAnnotatedClass(InteractionBasedValidation.class)
                .addAnnotatedClass(KnowledgeDomain.class)
                .addAnnotatedClass(KnowledgeLevel.class)
                .addAnnotatedClass(KnowledgeDomainBandwidthToken.class)
                .addAnnotatedClass(OutcomeBasedValidation.class)
                .addAnnotatedClass(Party.class)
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
                .addAnnotatedClass(OrganizationType.class)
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
                .addAnnotatedClass(Transformation.class)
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
                .setProperty(AvailableSettings.DEFAULT_SCHEMA, "public")
                .buildSessionFactory();
    }
}
