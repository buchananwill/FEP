package com.futuredyme.Sandbox.CoreTypes;

import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceCategoryType;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.futuredyme.Sandbox.CoreTypes.AcademicTypes.TEACHING;


@Component
public class InitializeTypes {

    private static final String APPLIED_SKILL = "Applied_skill";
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

    public static int getLevel(ServiceCategory serviceCategory) {
        String parentName = serviceCategory.getName();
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
            ServiceCategoryType.Builder catTypeBuilder = new ServiceCategoryType.Builder(session);

            // I.e. the sharing and developing of skills.
            ServiceCategoryType educational = catTypeBuilder.setName(AcademicTypes.EDUCATIONAL_CATEGORY_TYPE).build();

            // I.e. the applying of a skill.
            ServiceCategoryType appliedSkill = catTypeBuilder.setName(APPLIED_SKILL).build();

            // I.e. the division of children on the basis of their age and/or level of educational development.
            ServiceCategoryType academicYear = catTypeBuilder.setName(AcademicTypes.ACADEMIC_YEAR_NAME).build();

            // I.e. the grouping of skills and knowledge into distinct domains for learning.
            ServiceCategoryType academicSubject = catTypeBuilder.setName(AcademicTypes.ACADEMIC_SUBJECT_TYPE_NAME).build();

            // Service Product Categories
            ServiceCategory primaryEducation = new ServiceCategory(AcademicTypes.PRIMARY_EDUCATION, educational);
            ServiceCategory secondaryEducation = new ServiceCategory(AcademicTypes.SECONDARY_EDUCATION, educational);
            ServiceCategory higherEducation = new ServiceCategory(AcademicTypes.HIGHER_EDUCATION, educational);
            ServiceCategory furtherEducation = new ServiceCategory(AcademicTypes.FURTHER_EDUCATION, educational);

            session.persist(primaryEducation);
            session.persist(higherEducation);
            session.persist(furtherEducation);

            // I.e. the using of emotional intelligence to care for the individual.
            ServiceCategory pastoralSupport = new ServiceCategory(AcademicTypes.PASTORAL_SUPPORT_CATEGORY, appliedSkill);
            session.persist(pastoralSupport);

            // I.e. the transmission of knowledge of skills.
            ServiceCategory teachingCategory = new ServiceCategory(TEACHING, appliedSkill);
            session.persist(teachingCategory);


            // Service Product Types
            ServiceProductType teaching = new ServiceProductType.Builder(session)
                    .setServiceProductCategory(teachingCategory)
                    .setName(TEACHING)
                    .build();

            ServiceProductType secondaryTeaching = new ServiceProductType.Builder(session)
                    .setServiceProductCategory(secondaryEducation)
                    .setParentType(teaching)
                    .setName(AcademicTypes.SECONDARY_SCHOOL_TEACHING)
                    .build();

            ServiceProductType carouselTeaching = new ServiceProductType.Builder(session)
                    .setParentType(teaching)
                    .setName(AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE)
                    .build();

            ServiceProductType studentWelfare = new ServiceProductType.Builder(session)
                    .setServiceProductCategory(pastoralSupport)
                    .setName(AcademicTypes.STUDENT_WELFARE)
                    .build();

            ServiceProductType employmentServiceProductType = new ServiceProductType.Builder(session)
                    .setParentType(secondaryTeaching)
                    .setServiceProductCategory(teachingCategory)
                    .setName(PartyTypes.EMPLOYMENT_TYPE_NAME)
                    .build();

//          Role Types

            ServiceRoleType teachingRoleType = new ServiceRoleType.Builder(teaching)
                    .build();

            ServiceRoleType secondaryTeachingRoleType = new ServiceRoleType.Builder(secondaryTeaching)
                    .build();

            ServiceRoleType employmentServiceRoleType = new ServiceRoleType.Builder(employmentServiceProductType)
                    .build();
            ServiceRoleType tutorGroup = new ServiceRoleType.Builder(secondaryTeaching)
                    .setPersonCanPerformRole(false)
                    .setName(AcademicTypes.TUTOR_GROUP)
                    .build();

            ServiceRoleType studentSupportRoleType = new ServiceRoleType.Builder(studentWelfare)
                    .setName(AcademicTypes.STUDENT_SUPPORT_CATEGORY_NAME)
                    .build();
            ServiceRoleType formGroup = new ServiceRoleType.Builder(studentWelfare)
                    .setName(PartyTypes.FORM_GROUP_ROLE_TYPE_NAME)
                    .build();

            session.persist(teachingRoleType);
            session.persist(employmentServiceRoleType);
            session.persist(carouselTeaching);
            session.persist(teaching);

            session.persist(secondaryTeachingRoleType);
            session.persist(employmentServiceProductType);

            session.persist(studentSupportRoleType);
            session.persist(formGroup);
            session.persist(tutorGroup);

            compileSubjects(session, academicSubject);

            compileYears(session, academicYear);

            session.flush();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }


    }

    private void compileYears(Session session, ServiceCategoryType academicYear) {
        List<ServiceCategory> allYears = new ArrayList<>();
        allYears.add(new ServiceCategory(AcademicTypes.KS_3_YEAR_7, academicYear));
        allYears.add(new ServiceCategory(AcademicTypes.KS_3_YEAR_8, academicYear));
        allYears.add(new ServiceCategory(AcademicTypes.KS_3_YEAR_9, academicYear));
        allYears.add(new ServiceCategory(AcademicTypes.GCSE_YEAR_10, academicYear));
        allYears.add(new ServiceCategory(AcademicTypes.GCSE_YEAR_11, academicYear));
        allYears.add(new ServiceCategory(AcademicTypes.A_LEVEL_YEAR_12, academicYear));
        allYears.add(new ServiceCategory(AcademicTypes.A_LEVEL_YEAR_13, academicYear));
        allYears.forEach(session::persist);
    }

    private void compileSubjects(Session session, ServiceCategoryType academicSubject) {
        List<ServiceCategory> allSubjects = new ArrayList<>();
        allSubjects.add(new ServiceCategory(AcademicTypes.ART, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.BIOLOGY, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.CHEMISTRY, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.CLASSICAL_CIV, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.COMPUTING, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.DESIGN_AND_T, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.ECONOMICS, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.ENGLISH, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.FORM_PERIOD, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.FRENCH, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.GAMES, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.GEOGRAPHY, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.GERMAN, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.GP, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.HISTORY, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.LATIN, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.LEARNING_DEVELOPMENT, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.MATHS, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.MUSIC, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.PE, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.PHILOSOPHY, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.PHYSICS, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.RS, academicSubject));
        allSubjects.add(new ServiceCategory(AcademicTypes.REGISTRATION, academicSubject));
        allSubjects.forEach(session::persist);
    }
}
