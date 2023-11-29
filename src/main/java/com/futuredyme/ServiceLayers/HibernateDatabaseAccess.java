package com.futuredyme.ServiceLayers;


import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.BuildMetric;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.QueueTreeNode;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleInfinityCount;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Data.Generic.ServiceScheduling.*;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocation;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocationSize;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.GenericEntityPatternInstance;
import com.futuredyme.Data.Generic.GenericEntityPatternType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.HierarchicalPartyRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.HierarchicalPartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.*;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.HierarchicalPartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.HierarchicalPartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.*;
import com.futuredyme.Data.Generic.Scheduling.Models.*;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItemKey;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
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
                .addAnnotatedClass(ServiceProductCycleInfinityCount.class)
                .addAnnotatedClass(ServiceProductCycleNodeLink.class)
                .addAnnotatedClass(ConsumptionUnit.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CarouselOption.class)
                .addAnnotatedClass(KnowledgeDomainBandwidthToken.class)
                .addAnnotatedClass(CycleSubspan.class)
                .addAnnotatedClass(CycleSubspanGroup.class)
                .addAnnotatedClass(CycleSubspanJoin.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(DeliveryValidationType.class)
                .addAnnotatedClass(GenericEntityPatternInstance.class)
                .addAnnotatedClass(GenericEntityPatternType.class)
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
                .addAnnotatedClass(ProviderPartyRole.class)
                .addAnnotatedClass(Schedule.class)
                .addAnnotatedClass(ServicePartyRole.class)
                .addAnnotatedClass(ServiceProduct.class)
                .addAnnotatedClass(ServiceCategory.class)
                .addAnnotatedClass(ServiceProductCycle.class)
                .addAnnotatedClass(ServiceProductCycleEnrollment.class)
                .addAnnotatedClass(ServiceProductCycleOrderItemKey.class)
                .addAnnotatedClass(ServiceProductCycleOrder.class)
                .addAnnotatedClass(ServiceProductCycleOrderItem.class)
                .addAnnotatedClass(ServiceProductEnrollment.class)
                .addAnnotatedClass(ServiceProduct.class)
                .addAnnotatedClass(ServiceProductCycleSchema.class)
                .addAnnotatedClass(ServiceProductDelivery.class)
                .addAnnotatedClass(ServiceProductType.class)
                .addAnnotatedClass(ServiceProductTypeClosure.class)
                .addAnnotatedClass(ServiceRequirement.class)
                .addAnnotatedClass(ServiceCompetency.class)
                .addAnnotatedClass(SpanAllocation.class)
                .addAnnotatedClass(SpanAllocationSize.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(TimeSpanKey.class)
                .addAnnotatedClass(UserPartyRole.class)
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
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.SPEC_ACTION_DROP_AND_CREATE)
                .buildSessionFactory();
    }
}
