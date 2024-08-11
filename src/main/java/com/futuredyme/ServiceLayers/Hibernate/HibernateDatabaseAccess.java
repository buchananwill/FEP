package com.futuredyme.ServiceLayers.Hibernate;


import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetClosure;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Asset.AssetTypeClosure;
import com.futuredyme.Entities.Calendar.*;
import com.futuredyme.Entities.CarouselScheduling.*;
import com.futuredyme.Entities.Closures.ForceGraphAttributes;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Party.Graph.PartyGraph;
import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Party.Graph.PartyNodeRelationship;
import com.futuredyme.Entities.Party.Graph.PartyNodeRelationshipType;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Party.Person.PersonName;
import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeClosure;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.PartyRole;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Roles.Party.Provider.*;
import com.futuredyme.Entities.Roles.Party.Role;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleTypeClosure;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.Entities.Scheduling.Series.Schema.*;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Entities.Scheduling.Work.Projects.TaskSequenceSchema;
import com.futuredyme.Entities.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Entities.Scheduling.Work.Projects.WorkProject;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTaskUtilization;
import com.futuredyme.Entities.Scheduling.Work.Type.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshot;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.WorkSchemaNodeFeasibility;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomainClosure;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Time.*;
import com.futuredyme.ServiceLayers.Hibernate.InitBeans.CamelCaseToUnderscoresImplicitNamingStrategy;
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
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.ACTION_VALIDATE)
                .setImplicitNamingStrategy(new CamelCaseToUnderscoresImplicitNamingStrategy())
                .buildSessionFactory();

    }


    public static Configuration getSessionFactory() {
        return new Configuration()
                // Add the annotated classes here
                .addAnnotatedClass(Asset.class)
                .addAnnotatedClass(AssetClassificationItem.class)
                .addAnnotatedClass(AssetClosure.class)
                .addAnnotatedClass(AssetRole.class)
                .addAnnotatedClass(AssetRoleType.class)
                .addAnnotatedClass(AssetRoleTypeClosure.class)
                .addAnnotatedClass(AssetRoleTypeWorkTaskTypeSuitability.class)
                .addAnnotatedClass(AssetType.class)
                .addAnnotatedClass(AssetTypeClosure.class)
                .addAnnotatedClass(BandwidthFeasibilityLayer.class)
                .addAnnotatedClass(BandwidthFeasibilityLayerItem.class)
                .addAnnotatedClass(BuildMetric.class)
                .addAnnotatedClass(Calendar.class)
                .addAnnotatedClass(Carousel.class)
                .addAnnotatedClass(CarouselGroup.class)
                .addAnnotatedClass(CarouselGroupOption.class)
                .addAnnotatedClass(CarouselOption.class)
                .addAnnotatedClass(CarouselOrder.class)
                .addAnnotatedClass(CarouselOrderItem.class)
                .addAnnotatedClass(Cycle.class)
                .addAnnotatedClass(CycleLayer.class)
                .addAnnotatedClass(CycleLayerItem.class)
                .addAnnotatedClass(CycleSubspan.class)
                .addAnnotatedClass(CycleSubspanGroup.class)
                .addAnnotatedClass(CycleSubspanJoin.class)
                .addAnnotatedClass(DeliveryAllocation.class)
                .addAnnotatedClass(Event.class)
                .addAnnotatedClass(EventAttendance.class)
                .addAnnotatedClass(EventReason.class)
                .addAnnotatedClass(FeasibilityReport.class)
                .addAnnotatedClass(ForceGraphAttributes.class)
                .addAnnotatedClass(IntegerScalarProduct.class)
                .addAnnotatedClass(InteractionBasedValidation.class)
                .addAnnotatedClass(KnowledgeDomain.class)
                .addAnnotatedClass(KnowledgeDomainClosure.class)
                .addAnnotatedClass(KnowledgeLevel.class)
                .addAnnotatedClass(NodeAssignmentFeasibility.class)
                .addAnnotatedClass(WorkSchemaNodeFeasibility.class)
                .addAnnotatedClass(CycleSubspanGroupSnapshot.class)
                .addAnnotatedClass(Organization.class)
                .addAnnotatedClass(OrganizationRelationship.class)
                .addAnnotatedClass(OrganizationType.class)
                .addAnnotatedClass(OrganizationTypeClosure.class)
                .addAnnotatedClass(OutcomeBasedValidation.class)
                .addAnnotatedClass(Party.class)
                .addAnnotatedClass(PartyClassificationItem.class)
                .addAnnotatedClass(PartyGraph.class)
                .addAnnotatedClass(PartyNode.class)
                .addAnnotatedClass(PartyNodeRelationship.class)
                .addAnnotatedClass(PartyNodeRelationshipType.class)
                .addAnnotatedClass(PartyRole.class)
                .addAnnotatedClass(PartyRoleRelationship.class)
                .addAnnotatedClass(Person.class)
                .addAnnotatedClass(PersonName.class)
                .addAnnotatedClass(PersonNameJoin.class)
                .addAnnotatedClass(ProviderRole.class)
                .addAnnotatedClass(ProviderRoleAvailability.class)
                .addAnnotatedClass(ProviderRoleType.class)
                .addAnnotatedClass(ProviderRoleTypeClosure.class)
                .addAnnotatedClass(ProviderRoleTypeWorkTaskTypeSuitability.class)
                .addAnnotatedClass(QueueTreeNode.class)
                .addAnnotatedClass(Role.class)
                .addAnnotatedClass(Schedule.class)
                .addAnnotatedClass(ServiceCategory.class)
                .addAnnotatedClass(StaticDeliveryAllocation.class)
                .addAnnotatedClass(StaticDeliveryAllocationItem.class)
                .addAnnotatedClass(TaskSequenceSchema.class)
                .addAnnotatedClass(TaskSequenceSchemaItem.class)
                .addAnnotatedClass(TaskTypeClassification.class)
                .addAnnotatedClass(TaskTypeFeasibility.class)
                .addAnnotatedClass(TaskTypeClassificationItem.class)
                .addAnnotatedClass(TimeDivision.class)
                .addAnnotatedClass(TimeSpan.class)
                .addAnnotatedClass(UserRole.class)
                .addAnnotatedClass(UserRoleType.class)
                .addAnnotatedClass(UserRoleTypeClosure.class)
                .addAnnotatedClass(ValidationType.class)
                .addAnnotatedClass(WorkProject.class)
                .addAnnotatedClass(WorkProjectSeries.class)
                .addAnnotatedClass(WorkProjectSeriesAssignment.class)
                .addAnnotatedClass(WorkProjectSeriesEnrollment.class)
                .addAnnotatedClass(WorkProjectSeriesMetric.class)
                .addAnnotatedClass(WorkProjectSeriesNodeLink.class)
                .addAnnotatedClass(WorkProjectSeriesSchema.class)
                .addAnnotatedClass(WorkSchemaClosure.class)
                .addAnnotatedClass(WorkSchemaNode.class)
                .addAnnotatedClass(WorkSchemaNodeAssignment.class)
                .addAnnotatedClass(WorkSchemaNodeAssignment.class)
                .addAnnotatedClass(WorkTask.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(WorkTaskSeries.class)
                .addAnnotatedClass(WorkTaskSeriesUnit.class)
                .addAnnotatedClass(WorkTaskSeriesUnitEnrollment.class)
                .addAnnotatedClass(WorkTaskType.class)
                .addAnnotatedClass(WorkTaskTypeName.class)
                .addAnnotatedClass(WorkTaskTypeCycleLayerExclusion.class)
                .addAnnotatedClass(WorkTaskTypeResourceRequirement.class)
                .addAnnotatedClass(ResourceRequirementItem.class)
                .addAnnotatedClass(WorkTaskUtilization.class)
                // PostgreSQL
                .setProperty("hibernate.connection.url", DATABASE_URL)
                // Credentials
                .setProperty("hibernate.connection.username", DATABASE_USERNAME)
                .setProperty("hibernate.connection.password", DATABASE_PASSWORD);



    }

    public static SessionFactory getDropAndCreateSession() {
        return HibernateDatabaseAccess.getSessionFactory()
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, Action.ACTION_VALIDATE)
                .setImplicitNamingStrategy(new CamelCaseToUnderscoresImplicitNamingStrategy())
                .setProperty(AvailableSettings.DEFAULT_SCHEMA, "public")
                .buildSessionFactory();
    }
}
