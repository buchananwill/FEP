package com.futuredyme.ServiceLayers;


import com.futuredyme.Domain.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Domain.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.Domain.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Domain.WorkshopScheduling.Entities.*;
import com.futuredyme.Generic.Calendar.*;
import com.futuredyme.Generic.CarouselScheduling.*;
import com.futuredyme.Generic.Data.Roles.AssetRole;
import com.futuredyme.Generic.Data.Roles.Role;
import com.futuredyme.Generic.Data.Roles.UserRole;
import com.futuredyme.Generic.MetaData.Types.*;
import com.futuredyme.Generic.Data.Party.*;
import com.futuredyme.Generic.MetaData.Relationships.HierarchicalPartyRoleRelationship;
import com.futuredyme.Generic.MetaData.Relationships.PartyRelationship;
import com.futuredyme.Generic.Data.Resources.*;
import com.futuredyme.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Generic.PhysicalEntities.Roles.*;
import com.futuredyme.Generic.Timetables.Models.*;
import com.futuredyme.Generic.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Generic.ServiceScheduling.Schema.DeliveryAllocationSize;
import com.futuredyme.Generic.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Generic.ServiceScheduling.*;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Generic.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import com.futuredyme.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Generic.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.Generic.Services.ServiceCategory;
import com.futuredyme.Generic.Services.ServiceProductType;
import com.futuredyme.Generic.Services.ServiceProductTypeClosure;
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
                .addAnnotatedClass(AssetType.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(EventReason.class)
                .addAnnotatedClass(ScheduleWorkshopTime.class)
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
                .addAnnotatedClass(DeliveryValidationType.class)
                .addAnnotatedClass(EventBoundary.class)
                .addAnnotatedClass(EventBoundaryStart.class)
                .addAnnotatedClass(EventBoundaryEnd.class)
                .addAnnotatedClass(EventOverlap.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationship.class)
                .addAnnotatedClass(HierarchicalPartyRoleRelationshipType.class)
                .addAnnotatedClass(com.futuredyme.Generic.PhysicalEntities.RoleRelationships.HierarchicalPartyRoleRelationship.class)
                .addAnnotatedClass(com.futuredyme.Generic.PhysicalEntities.RoleRelationships.HierarchicalPartyRoleRelationshipType.class)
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
                // PostgreSQL
                .setProperty("hibernate.connection.url", DATABASE_URL)
                // Credentials
                .setProperty("hibernate.connection.username", DATABASE_USERNAME)
                .setProperty("hibernate.connection.password", DATABASE_PASSWORD)
                // SQL statement logging
//                .setProperty(AvailableSettings.SHOW_SQL, TRUE.toString())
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
