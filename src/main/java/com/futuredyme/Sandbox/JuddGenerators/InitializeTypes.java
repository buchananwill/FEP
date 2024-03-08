package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.Physical.Asset.AssetType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;


import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;


@Component
@Profile("init-judd")
public class InitializeTypes {

    private static final Logger logger = LoggerFactory.getLogger(InitializeTypes.class);

    private final SessionFactory sessionFactory;


    // Party Types
    private  final OrganizationType DIVISION = new OrganizationType(PartyAndRoleTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    private  final OrganizationType DEPARTMENT = new OrganizationType(PartyAndRoleTypes.DEPARTMENT_TYPE_NAME);
    private  final OrganizationType STUDENT_GROUP = new OrganizationType(PartyAndRoleTypes.STUDENT_USER_ROLE_NAME);
    private  final OrganizationType YEAR_GROUP = new OrganizationType(PartyAndRoleTypes.YEAR_GROUP_TYPE_NAME, STUDENT_GROUP);
    private  final OrganizationType YEAR_GROUP_COHORT = new OrganizationType(PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME, STUDENT_GROUP);

    // Relationship Types
    private  final PartyRelationshipType MEMBERSHIP = new PartyRelationshipType(PartyAndRoleTypes.MEMBERSHIP_RELATIONSHIP_TYPE_NAME);
    private  final PartyRelationshipType YEAR_GROUP_MEMBERSHIP = new PartyRelationshipType(PartyAndRoleTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME).setParentType(MEMBERSHIP);

    // Asset Type
    private  final AssetType PREMISES = new AssetType(AssetTypes.PREMISES_ASSET_TYPE_NAME, false, false, null);
    private  final AssetType LEARNING_SPACE = new AssetType(AssetTypes.LEARNING_SPACE_ASSET_TYPE_NAME, false, false, PREMISES);
    private  final AssetType CLASS_ROOM = new AssetType(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, false, false, LEARNING_SPACE);
    // AssetGroupType
    private  final AssetType BUILDING = new AssetType(AssetTypes.BUILDING_ASSET_TYPE_NAME, false, false, PREMISES);
    private  final AssetType FLOOR = new AssetType(AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME, false, false, PREMISES);
    private  final AssetType CAMPUS = new AssetType(AssetTypes.CAMPUS_ASSET_TYPE_NAME, false, false, PREMISES);


    public InitializeTypes(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public static int getLevel(KnowledgeDomain knowledgeDomain) {
        String parentName = knowledgeDomain.getName();
        int colonPosition = parentName.indexOf(":");
        return Integer.parseInt(parentName.substring(0, colonPosition));
    }

    public void run() {
        Transaction tx = null;

        try (Session session = sessionFactory.openSession()) {
            try {
                tx = session.beginTransaction();

                session.persist(DIVISION);
                session.persist(DEPARTMENT);

                session.persist(PREMISES);
                session.persist(LEARNING_SPACE);
                session.persist(CLASS_ROOM);
                session.persist(BUILDING);
                session.persist(FLOOR);
                session.persist(CAMPUS);
                session.persist(MEMBERSHIP);
                session.persist(YEAR_GROUP_MEMBERSHIP);


                session.persist(STUDENT_GROUP);
                session.persist(YEAR_GROUP);
                session.persist(YEAR_GROUP_COHORT);

                InteractionBasedValidation attendance = new InteractionBasedValidation(ServiceConstants.ATTENDANCE);
                session.persist(attendance);

                ServiceCategory.Builder categoryBuilder = new ServiceCategory.Builder();

                // UK Education in General
                ServiceCategory ukEducationServiceCategory = categoryBuilder
                        .setKnowledgeLevelDescriptor(AcademicConstants.STAGE)
                        .setKnowledgeDomainDescriptor(AcademicConstants.CURRICULUM)
                        .setName(AcademicConstants.UK_EDUCATION_SYSTEM)
                        .build();

                for (String domain : List.of(ACADEMIC, PSHE)) {
                    new KnowledgeDomain(domain, ukEducationServiceCategory);
                }

                int stageOrdinal = 1;
                for (String stage : List.of(EARLY_YEARS, PRIMARY, SECONDARY, FURTHER, HIGHER)) {
                    new KnowledgeLevel(stage, ukEducationServiceCategory, stageOrdinal);
                    stageOrdinal++;
                }

                for (KnowledgeLevel knowledgeLevel : ukEducationServiceCategory.getKnowledgeLevels()) {
                    for (KnowledgeDomain knowledgeDomain : ukEducationServiceCategory.getKnowledgeDomains()) {
                        new WorkTaskType.Builder()
                                .setDeliveryValidationType(attendance)
                                .setServiceCategory(ukEducationServiceCategory)
                                .setKnowledgeLevel(knowledgeLevel)
                                .setKnowledgeDomain(knowledgeDomain)
                                .build();
                    }
                }


                // Secondary Education specifically
                ServiceCategory secondaryEducation = categoryBuilder
                        .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                        .setKnowledgeDomainDescriptor(ACADEMIC_SUBJECT)
                        .setName(SECONDARY)
                        .build();


                // I.e. the using of emotional intelligence to care for the individual.
                ServiceCategory pastoralSupport = categoryBuilder
                        .setKnowledgeLevelDescriptor(SUPPORT_LEVEL)
                        .setKnowledgeDomainDescriptor(SUPPORT_TYPE)
                        .setName(PASTORAL_SUPPORT)
                        .build();
                session.persist(pastoralSupport);


                // Service Product Types
                KnowledgeDomain generalKnowledge = new KnowledgeDomain(GENERAL, secondaryEducation);

                for (String subject : SUBJECTS) {
                    new KnowledgeDomain(subject, secondaryEducation);
                }

                int yearOrdinal = 7;
                for (String academicYear : ACADEMIC_YEARS) {
                    KnowledgeLevel knowledgeLevel = new KnowledgeLevel(academicYear, secondaryEducation, yearOrdinal);
                    yearOrdinal++;
                    WorkTaskType generalYearGroupProductType = new WorkTaskType.Builder()
                            .setKnowledgeDomain(generalKnowledge)
                            .setKnowledgeLevel(knowledgeLevel)
                            .setServiceCategory(secondaryEducation)
                            .setDeliveryValidationType(attendance)
                            .setName(AcademicConstants.TEACHING + " Year " + knowledgeLevel.getName())
                            .build();
                }

                session.persist(secondaryEducation);

                session.flush();
                tx.commit();
            } catch (Exception e) {
                if (tx != null && tx.isActive()) tx.rollback();

                throw new RuntimeException(e);
            }
        } catch (Exception e) {
        }


    }



}
