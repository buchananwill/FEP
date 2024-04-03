package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.Physical.Asset.AssetType;
import com.futuredyme.Data.Generic.Physical.Asset.AssetTypeClosure;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleType;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Hibernate.Create;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;


@Component
@Profile("init-judd")
public class InitializeTypes {

    private static final Logger logger = LoggerFactory.getLogger(InitializeTypes.class);
    public static final String CLASS_BLOCK = "Class Block";
    public static final String SECONDARY_SCHOOL = "Secondary School";

    private final SessionFactory sessionFactory;


    // Party Types
    private  final OrganizationType DIVISION = new OrganizationType(PartyAndRoleTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    private  final OrganizationType DEPARTMENT = new OrganizationType(PartyAndRoleTypes.DEPARTMENT_TYPE_NAME);
    private  final OrganizationType STUDENT_GROUP = new OrganizationType(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);
    private  final OrganizationType YEAR_GROUP = new OrganizationType(PartyAndRoleTypes.YEAR_GROUP_TYPE_NAME, STUDENT_GROUP);
    private  final OrganizationType YEAR_GROUP_COHORT = new OrganizationType(PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME, STUDENT_GROUP);

    // Role Types

    private final UserRoleType STUDENT_USER_ROLE_TYPE = new UserRoleType(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);

    private final AssetRoleType CLASSROOM_ROLE_TYPE = new AssetRoleType(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME);

    private final ProviderRoleType TEACHER_ROLE_TYPE = new ProviderRoleType(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME);


    private final ProviderRoleType FACULTY_ROLE_TYPE = new ProviderRoleType(PartyAndRoleTypes.FACULTY_GROUP_NAME);



    // Relationship Types
    private  final PartyRelationshipType MEMBERSHIP = new PartyRelationshipType(PartyAndRoleTypes.MEMBERSHIP_RELATIONSHIP_TYPE_NAME);
    private  final PartyRelationshipType YEAR_GROUP_MEMBERSHIP = new PartyRelationshipType(PartyAndRoleTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME).setParentType(MEMBERSHIP);

    // Asset Type
    private  final AssetType PREMISES = new AssetType(AssetTypes.PREMISES_ASSET_TYPE_NAME, false);
    private  final AssetType LEARNING_SPACE = new AssetType(AssetTypes.LEARNING_SPACE_ASSET_TYPE_NAME, false);
    private  final AssetType CLASS_ROOM = new AssetType(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, false);
    private  final AssetType BUILDING = new AssetType(AssetTypes.BUILDING_ASSET_TYPE_NAME, false);
    private  final AssetType FLOOR = new AssetType(AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME, false);
    private  final AssetType CAMPUS = new AssetType(AssetTypes.CAMPUS_ASSET_TYPE_NAME, false);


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

                BUILDING.attachToParent(PREMISES);
                FLOOR.attachToParent(PREMISES);
                LEARNING_SPACE.attachToParent(PREMISES);
                CAMPUS.attachToParent(PREMISES);
                CLASS_ROOM.attachToParent(LEARNING_SPACE);

                List<AssetTypeClosure> assetTypeClosures = BUILDING.getAllNodes().stream()
                        .map(AssetType::getAllClosures)
                        .flatMap(List::stream)
                        .distinct()
                        .toList();

                Create.persistEntityList(session, assetTypeClosures);

                // Rel Types
                session.persist(MEMBERSHIP);
                session.persist(YEAR_GROUP_MEMBERSHIP);

                // Org Types
                session.persist(STUDENT_GROUP);
                session.persist(YEAR_GROUP);
                session.persist(YEAR_GROUP_COHORT);

                OrganizationType classBlock = new OrganizationType(CLASS_BLOCK, STUDENT_GROUP);
                session.persist(classBlock);

                List<OrganizationType> yearBlockTypeList = new ArrayList<>();
                for (int i = 0; i < 7; i++) {
                    String yearBlockTypeName = String.format("Year %s", i + 7);
                    OrganizationType organizationType = new OrganizationType(yearBlockTypeName, classBlock);
                    yearBlockTypeList.add(organizationType);
                }
                Create.persistEntityList(session, yearBlockTypeList);
                OrganizationType secondarySchoolOrgType = new OrganizationType(SECONDARY_SCHOOL);
                session.persist(secondarySchoolOrgType);

                // Role Types

                session.persist(STUDENT_USER_ROLE_TYPE);
                session.persist(CLASSROOM_ROLE_TYPE);
                session.persist(TEACHER_ROLE_TYPE);
                session.persist(FACULTY_ROLE_TYPE);

                InteractionBasedValidation attendance = new InteractionBasedValidation(ServiceConstants.ATTENDANCE);
                session.persist(attendance);

                ServiceCategory.Builder categoryBuilder = new ServiceCategory.Builder();

                // UK Education in General
                ServiceCategory ukEducationServiceCategory = categoryBuilder
                        .setKnowledgeLevelDescriptor(AcademicConstants.STAGE)
                        .setKnowledgeDomainDescriptor(AcademicConstants.CURRICULUM)
                        .setName(AcademicConstants.UK_EDUCATION_SYSTEM)
                        .build();
                session.persist(ukEducationServiceCategory);

                List<KnowledgeDomain> knowledgeDomains = new ArrayList<>();
                for (String domain : List.of(ACADEMIC, PSHE)) {
                    KnowledgeDomain knowledgeDomain = new KnowledgeDomain(domain, ukEducationServiceCategory);
                    knowledgeDomains.add(knowledgeDomain);
                }

                List<KnowledgeLevel> knowledgeLevels = new ArrayList<>();
                int stageOrdinal = 1;
                for (String stage : List.of(EARLY_YEARS, PRIMARY, SECONDARY, FURTHER, HIGHER)) {
                    KnowledgeLevel knowledgeLevel = new KnowledgeLevel(stage, ukEducationServiceCategory, stageOrdinal);
                    stageOrdinal++;
                    knowledgeLevels.add(knowledgeLevel);
                }
                Create.persistEntityList(session, knowledgeLevels);
                Create.persistEntityList(session, knowledgeDomains);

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
                session.persist(secondaryEducation);

                // I.e. the using of emotional intelligence to care for the individual.
                ServiceCategory pastoralSupport = categoryBuilder
                        .setKnowledgeLevelDescriptor(SUPPORT_LEVEL)
                        .setKnowledgeDomainDescriptor(SUPPORT_TYPE)
                        .setName(PASTORAL_SUPPORT)
                        .build();
                session.persist(pastoralSupport);

                // Work Task Types
                KnowledgeDomain generalKnowledge = new KnowledgeDomain(GENERAL, secondaryEducation);
                session.persist(generalKnowledge);

                WorkTaskType secondaryTeaching = new WorkTaskType.Builder()
                        .setKnowledgeDomain(generalKnowledge)
                        .setKnowledgeLevel(knowledgeLevels.get(2))
                        .setServiceCategory(secondaryEducation)
                        .setDeliveryValidationType(attendance)
                        .setName(TEACHING)
                        .build();


                knowledgeLevels.clear();
                knowledgeDomains.clear();
                for (String subject : SUBJECTS) {
                    knowledgeDomains.add(new KnowledgeDomain(subject, secondaryEducation));
                }



                List<WorkTaskType> workTaskTypes = new ArrayList<>();
                workTaskTypes.add(secondaryTeaching);
                int yearOrdinal = 7;
                for (String academicYear : ACADEMIC_YEARS) {
                    KnowledgeLevel knowledgeLevel = new KnowledgeLevel(academicYear, secondaryEducation, yearOrdinal);
                    knowledgeLevels.add(knowledgeLevel);
                    yearOrdinal++;
                    WorkTaskType generalYearGroupProductType = new WorkTaskType.Builder()
                            .setParentType(secondaryTeaching)
                            .setKnowledgeDomain(generalKnowledge)
                            .setKnowledgeLevel(knowledgeLevel)
                            .setServiceCategory(secondaryEducation)
                            .setDeliveryValidationType(attendance)
                            .setName(AcademicConstants.TEACHING + " Year " + knowledgeLevel.getName())
                            .build();
                    workTaskTypes.add(generalYearGroupProductType);
                }
                Create.persistEntityList(session, knowledgeDomains);
                Create.persistEntityList(session, knowledgeLevels);
                Create.persistEntityList(session, workTaskTypes);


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
