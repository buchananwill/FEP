package com.futuredyme.ServiceLayers;


import com.futuredyme.DomainData.WorkshopScheduling.ScheduleEvent;
import com.futuredyme.DomainData.WorkshopScheduling.ScheduleEventAttendance;
import com.futuredyme.DomainData.WorkshopScheduling.WorkshopTask;
import com.futuredyme.GenericData.CarouselScheduling.*;
import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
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
import com.futuredyme.GenericData.Scheduling.Models.*;
import com.futuredyme.GenericData.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.Schema.DeliveryAllocationSize;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.*;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.GenericData.Services.ServiceProductTypeClosure;
import com.futuredyme.Inheritance.*;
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
                .addAnnotatedClass(AssetConsumptionRecord.class)
                .addAnnotatedClass(AssetGroup.class)
                .addAnnotatedClass(AssetGroupType.class)
                .addAnnotatedClass(AssetType.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(QueueTreeNode.class)
                .addAnnotatedClass(ConsumptionUnit.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CarouselGroup.class)
                .addAnnotatedClass(CarouselOrder.class)
                .addAnnotatedClass(CarouselOrderItem.class)
                .addAnnotatedClass(CarouselOption.class)
                .addAnnotatedClass(KnowledgeDomainBandwidthToken.class)
                .addAnnotatedClass(CycleSubspan.class)
                .addAnnotatedClass(CycleSubspanGroup.class)
                .addAnnotatedClass(CycleSubspanJoin.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(DeliveryValidationType.class)
                .addAnnotatedClass(HierarchicalPartyRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRelationshipType.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationshipType.class)
                .addAnnotatedClass(InteractionBasedValidation.class)
                .addAnnotatedClass(KnowledgeDomain.class)
                .addAnnotatedClass(KnowledgeLevel.class)
                .addAnnotatedClass(OutcomeBasedValidation.class)
                .addAnnotatedClass(Party.class)
                .addAnnotatedClass(PartyGroup.class)
                .addAnnotatedClass(PartyGroupType.class)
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
                .addAnnotatedClass(ScheduleEvent.class)
                .addAnnotatedClass(ScheduleEventAttendance.class)
                .addAnnotatedClass(DeliveryAllocation.class)
                .addAnnotatedClass(DeliveryAllocationSize.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(UserRole.class)
                .addAnnotatedClass(Utilization.class)
                .addAnnotatedClass(UtilizationType.class)
                .addAnnotatedClass(WorkshopTask.class)
                .addAnnotatedClass(ReferencingEachSubEntity.class)
                .addAnnotatedClass(ReferencingEitherSubEntity.class)
                .addAnnotatedClass(ReferencingEntityDouble.class)
                .addAnnotatedClass(ReferencingEntityString.class)
                .addAnnotatedClass(ReferencingSuperEntity.class)
                .addAnnotatedClass(SubEntityWithDouble.class)
                .addAnnotatedClass(SubEntityWithString.class)
                .addAnnotatedClass(SuperEntity.class)
                .addAnnotatedClass(NestedEntity.class)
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
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.SPEC_ACTION_DROP_AND_CREATE)
                .buildSessionFactory();
    }
}
