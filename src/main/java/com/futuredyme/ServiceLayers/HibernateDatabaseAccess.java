package com.futuredyme.ServiceLayers;


import com.futuredyme.Development.Boundaries.EventBoundary;
import com.futuredyme.Development.Boundaries.EventBoundaryEnd;
import com.futuredyme.Development.Boundaries.EventBoundaryStart;
import com.futuredyme.Development.Boundaries.EventOverlap;
import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.*;
import com.futuredyme.GenericData.Calendar.*;
import com.futuredyme.GenericData.CarouselScheduling.*;
import com.futuredyme.GenericData.PhysicalEntities.Party.*;
import com.futuredyme.GenericData.PhysicalEntities.PartyRelationships.HierarchicalPartyRelationship;
import com.futuredyme.GenericData.PhysicalEntities.PartyRelationships.HierarchicalPartyRelationshipType;
import com.futuredyme.GenericData.PhysicalEntities.PartyRelationships.PartyRelationship;
import com.futuredyme.GenericData.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.*;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.HierarchicalPartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.HierarchicalPartyRoleRelationshipType;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.Roles.*;
import com.futuredyme.GenericData.Timetables.Models.*;
import com.futuredyme.GenericData.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.ServiceScheduling.Schema.DeliveryAllocationSize;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.*;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.GenericData.Services.ServiceProductTypeClosure;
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
                .addAnnotatedClass(AssetConsumptionRecord.class)
                .addAnnotatedClass(AssetGroup.class)
                .addAnnotatedClass(AssetGroupType.class)
                .addAnnotatedClass(AssetType.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(EventReason.class)
                .addAnnotatedClass(QueueTreeNode.class)
                .addAnnotatedClass(ConsumptionUnit.class)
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
                .addAnnotatedClass(DeliveryValidationType.class)
                .addAnnotatedClass(EventBoundary.class)
                .addAnnotatedClass(EventBoundaryStart.class)
                .addAnnotatedClass(EventBoundaryEnd.class)
                .addAnnotatedClass(EventOverlap.class)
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
                .addAnnotatedClass(ServiceProduct.class)
                .addAnnotatedClass(ServiceCategory.class)
                .addAnnotatedClass(ServiceProductSeries.class)
                .addAnnotatedClass(ServiceProductSeriesEnrollment.class)
                .addAnnotatedClass(ServiceProductCycleMetric.class)
                .addAnnotatedClass(ServiceProductCycleNodeLink.class)
                .addAnnotatedClass(ServiceProductEnrollment.class)
                .addAnnotatedClass(ServiceProduct.class)
                .addAnnotatedClass(ServiceProductSeriesSchema.class)
                .addAnnotatedClass(ServiceProductDelivery.class)
                .addAnnotatedClass(ServiceProductType.class)
                .addAnnotatedClass(ServiceProductTypeClosure.class)
                .addAnnotatedClass(ServiceRequirement.class)
                .addAnnotatedClass(ServiceCompetency.class)
                .addAnnotatedClass(Schedule.class)
                .addAnnotatedClass(Event.class)
                .addAnnotatedClass(EventAttendance.class)
                .addAnnotatedClass(DeliveryAllocation.class)
                .addAnnotatedClass(DeliveryAllocationSize.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(UserRole.class)
                .addAnnotatedClass(Utilization.class)
                .addAnnotatedClass(UtilizationType.class)
                .addAnnotatedClass(WorkshopTask.class)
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
