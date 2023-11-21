package com.futuredyme.Sandbox.CoreTypes;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.futuredyme.Sandbox.CoreTypes.AcademicTypes.SECONDARY_EDUCATION;


@Component
public class InitializeTypes {

    public static final String ATTENDANCE = "Attendance";
    private final SessionFactory sessionFactory;

    public static final int ENTRY_YEAR_AT_SECONDARY_UK = 7;
    public static final int LOWER_SCHOOL_TUTOR_GROUP_SIZE = 30;
    public static final int ELECTIVES_TUTOR_GROUP_SIZE = 25;


    // Party Types
    private static final PartyGroupType DIVISION = new PartyGroupType(PartyTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    private static final PartyGroupType DEPARTMENT = new PartyGroupType(PartyTypes.DEPARTMENT_TYPE_NAME);
    private static final PartyGroupType STUDENT_GROUP = new PartyGroupType(PartyTypes.STUDENT_USER_ROLE_NAME);
    private static final PartyGroupType YEAR_GROUP = new PartyGroupType(PartyTypes.YEAR_GROUP_TYPE_NAME, STUDENT_GROUP);
    private static final PartyGroupType YEAR_GROUP_COHORT = new PartyGroupType(PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME, STUDENT_GROUP);

    // Relationship Types
    private static final PartyRelationshipType MEMBERSHIP = new PartyRelationshipType(PartyTypes.MEMBERSHIP_RELATIONSHIP_TYPE_NAME);
    private static final PartyRelationshipType YEAR_GROUP_MEMBERSHIP = new PartyRelationshipType(PartyTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME).setParentType(MEMBERSHIP);

    // Asset Type
    private static final AssetType PREMISES = new AssetType(AssetTypes.PREMISES_ASSET_TYPE_NAME, false, false, null);
    private static final AssetType LEARNING_SPACE = new AssetType(AssetTypes.LEARNING_SPACE_ASSET_TYPE_NAME, false, false, PREMISES);
    private static final AssetType CLASS_ROOM = new AssetType(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, false, false, LEARNING_SPACE);
    // AssetGroupType
    private static final AssetGroupType BUILDING = new AssetGroupType(AssetTypes.BUILDING_ASSET_TYPE_NAME);
    private static final AssetGroupType FLOOR = new AssetGroupType(AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);
    private static final AssetGroupType CAMPUS = new AssetGroupType(AssetTypes.CAMPUS_ASSET_GROUP_TYPE_NAME);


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

            // Service Product Category Types
            ServiceCategory.Builder categoryBuilder = new ServiceCategory.Builder(session);

            // I.e. the sharing and developing of skills.
            ServiceCategory secondaryEducation = categoryBuilder
                    .setName(AcademicTypes.SECONDARY_EDUCATION)
                    .setKnowledgeDomainDescriptor(AcademicTypes.ACADEMIC_SUBJECT_NAME)
                    .setKnowledgeLevelDescriptor(AcademicTypes.ACADEMIC_YEAR_NAME)
                    .build();

            session.persist(secondaryEducation);


            // I.e. the using of emotional intelligence to care for the individual.
            ServiceCategory pastoralSupport = new ServiceCategory.Builder(session)
            .setName(AcademicTypes.PASTORAL_SUPPORT_CATEGORY)
                    .setKnowledgeDomainDescriptor(AcademicTypes.SUPPORT_TYPE)
                    .setKnowledgeLevelDescriptor(AcademicTypes.ACADEMIC_YEAR_NAME)
                            .build();
            session.persist(pastoralSupport);

            InteractionBasedValidation attendance = new InteractionBasedValidation(ATTENDANCE);

            // Service Product Types
            KnowledgeDomain knowledgeDomain = new KnowledgeDomain(SECONDARY_EDUCATION, secondaryEducation);

            session.persist(knowledgeDomain);
            session.persist(attendance);


//          Role Types

////            ServiceRoleType teachingRoleType = new ServiceRoleType.Builder(teaching)
////                    .build();
////
////            ServiceRoleType secondaryTeachingRoleType = new ServiceRoleType.Builder(secondaryTeaching)
////                    .build();
////
////            ServiceRoleType employmentServiceRoleType = new ServiceRoleType.Builder(employmentServiceProductType)
////                    .build();
////
////
////            ServiceRoleType studentSupportRoleType = new ServiceRoleType.Builder(studentWelfare)
////                    .setName(AcademicTypes.STUDENT_SUPPORT_CATEGORY_NAME)
////                    .build();
////            ServiceRoleType formGroup = new ServiceRoleType.Builder(studentWelfare)
////                    .setName(PartyTypes.FORM_GROUP_ROLE_TYPE_NAME)
////                    .build();
//
//            session.persist(teachingRoleType);
//            session.persist(employmentServiceRoleType);
//            session.persist(carouselTeaching);
//            session.persist(teaching);
//
//            session.persist(secondaryTeachingRoleType);
//            session.persist(employmentServiceProductType);
//
//            session.persist(studentSupportRoleType);
//            session.persist(formGroup);
//            session.persist(tutorGroup);

            compileSubjects(session, secondaryEducation);

            compileYears(session, secondaryEducation);

            session.flush();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }


    }

    private void compileYears(Session session, ServiceCategory secondaryEducationServiceCategory) {
        List<KnowledgeLevel> allYears = new ArrayList<>();
        allYears.add(new KnowledgeLevel(AcademicTypes.KS_3_YEAR_7, secondaryEducationServiceCategory, 7));
        allYears.add(new KnowledgeLevel(AcademicTypes.KS_3_YEAR_8, secondaryEducationServiceCategory, 8));
        allYears.add(new KnowledgeLevel(AcademicTypes.KS_3_YEAR_9, secondaryEducationServiceCategory, 9));
        allYears.add(new KnowledgeLevel(AcademicTypes.GCSE_YEAR_10, secondaryEducationServiceCategory, 10));
        allYears.add(new KnowledgeLevel(AcademicTypes.GCSE_YEAR_11, secondaryEducationServiceCategory, 11));
        allYears.add(new KnowledgeLevel(AcademicTypes.A_LEVEL_YEAR_12, secondaryEducationServiceCategory, 12));
        allYears.add(new KnowledgeLevel(AcademicTypes.A_LEVEL_YEAR_13, secondaryEducationServiceCategory, 13));
        allYears.forEach(session::persist);
    }

    private void compileSubjects(Session session, ServiceCategory secondaryEducationServiceCategory) {
        List<KnowledgeDomain> allSubjects = new ArrayList<>();
        allSubjects.add(new KnowledgeDomain(AcademicTypes.ART, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.BIOLOGY, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.CHEMISTRY, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.CLASSICAL_CIV, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.COMPUTING, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.DESIGN_AND_T, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.ECONOMICS, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.ENGLISH, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.FORM_PERIOD, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.FRENCH, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.GAMES, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.GEOGRAPHY, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.GERMAN, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.GP, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.HISTORY, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.LATIN, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.LEARNING_DEVELOPMENT, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.MATHS, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.MUSIC, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.PE, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.PHILOSOPHY, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.PHYSICS, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.RS, secondaryEducationServiceCategory));
        allSubjects.add(new KnowledgeDomain(AcademicTypes.REGISTRATION, secondaryEducationServiceCategory));
        allSubjects.forEach(session::persist);
    }
}
