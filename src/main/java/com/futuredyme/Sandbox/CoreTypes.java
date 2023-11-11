package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductCategoryType;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class CoreTypes {

    private final SessionFactory sessionFactory;

    public static final int ENTRY_YEAR_AT_SECONDARY_UK = 7;
    public static final int LOWER_SCHOOL_TUTOR_GROUP_SIZE = 30;
    public static final int ELECTIVES_TUTOR_GROUP_SIZE = 25;

    // Strings
    public static final String FORM_GROUP_MEMBERSHIP_ROLE_RELATIONSHIP_NAME = "Form group membership.";
    public static final String ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX = "Entry Year";
    public static final String ACADEMIC_YEAR_NAME = "Academic Year";
    public static final String BUILDING_ASSET_TYPE_NAME = "Building";
    public static final String CAMPUS_ASSET_GROUP_TYPE_NAME = "Campus";
    public static final String CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME = "Carousel";
    public static final String CLASS_ROOM_ASSET_TYPE_NAME = "Class Room";
    public static final String DEPARTMENT_TYPE_NAME = "Department";
    public static final String EDUCATION_TYPE_NAME = "Education";
    public static final String ACADEMIC_SUBJECT_TYPE_NAME = "Academic Subject";
    public static final String PASTORAL_CARE_SERVICE_ROLE_TYPE = "Pastoral Care";
    public static final String STUDENT_SUPPORT_SERVICE_CATEGORY_NAME = "Student Support";
    public static final String EMPLOYMENT_RELATIONSHIP_TYPE_NAME = "Employment";
    public static final String FACULTY_GROUP_NAME = "Faculty";
    public static final String FLOOR_OF_BUILDING_ASSET_TYPE_NAME = "Floor";
    public static final String LEARNING_SPACE_ASSET_TYPE_NAME = "Learning Space";
    public static final String LESSON_SERVICE_PRODUCT_TYPE_NAME = "Lesson";
    public static final String ORGANISATION_DIVISION_GROUP_TYPE_NAME = "Division";
    public static final String PREMISES_ASSET_TYPE_NAME = "Premises";
    public static final String SECONDARY_SCHOOL_SERVICE_PRODUCT_TYPE_NAME = "Secondary School";
    public static final String STUDENT_USER_ROLE_NAME = "Student";
    public static final String TEACHER_PROVIDER_ROLE_NAME = "Teacher";
    public static final String TEACHING_NAME = "Teaching";
    public static final String CARING_CATEGORY_TYPE_NAME = "Caring";
    public static final String MEMBERSHIP_RELATIONSHIP_TYPE_NAME = "Membership";
    public static final String YEAR_GROUP_MEMBERSHIP_TYPE_NAME = "Year Group Membership";
    public static final String YEAR_GROUP_TYPE_NAME = "Year Group";
    public static final String YEAR_GROUP_COHORT_TYPE_NAME = "Year Group Cohort";
    public static final String FORM_GROUP_ROLE_TYPE_NAME = "Form Group";
    public static final String TUTOR_GROUP_ROLE_TYPE_NAME = "Tutor Group";
    public static final String KS_3_YEAR_7 = "7: KS3";
    public static final String KS_3_YEAR_8 = "8: KS3";
    public static final String KS_3_YEAR_9 = "9: KS3";
    public static final String GCSE_YEAR_10 = "10: GCSE";
    public static final String GCSE_YEAR_11 = "11: GCSE";
    public static final Integer YEAR_7 = 7;
    public static final Integer YEAR_8 = 8;
    public static final Integer YEAR_9 = 9;
    public static final Integer YEAR_10 = 10;
    public static final Integer YEAR_11 = 11;
    public static final Integer YEAR_12 = 12;
    public static final Integer YEAR_13 = 13;
    public static final String A_LEVEL_YEAR_12 = "12: A-Level";
    public static final String A_LEVEL_YEAR_13 = "13: A-Level";
    public static final String ART = "Art";
    public static final String BIOLOGY = "Biology";
    public static final String CHEMISTRY = "Chemistry";
    public static final String CLASSICAL_CIV = "Classical Civ";
    public static final String COMPUTING = "Computing";
    public static final String DESIGN_AND_T = "Design And T";
    public static final String ECONOMICS = "Economics";
    public static final String ENGLISH = "English";
    public static final String FORM_PERIOD = "Form Period";
    public static final String FRENCH = "French";
    public static final String FURTHER_MATHS_1 = "Further Maths 1";
    public static final String FURTHER_MATHS_2 = "Further Maths 2";
    public static final String GAMES = "Games";
    public static final String GEOGRAPHY = "Geography";
    public static final String GERMAN = "German";
    public static final String GP = "GP";
    public static final String HISTORY = "History";
    public static final String LATIN = "Latin";
    public static final String LEARNING_DEVELOPMENT = "Learning Development";
    public static final String MATHS = "Maths";
    public static final String MUSIC = "Music";
    public static final String PE = "PE";
    public static final String PHILOSOPHY = "Philosophy";
    public static final String PHYSICS = "Physics";
    public static final String RS = "RS";
    public static final String REGISTRATION = "Registration";


    // Party Types
    private static final PartyGroupType DIVISION = new PartyGroupType(ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    private static final PartyGroupType DEPARTMENT = new PartyGroupType(DEPARTMENT_TYPE_NAME);
    private static final PartyGroupType STUDENT_GROUP = new PartyGroupType(STUDENT_USER_ROLE_NAME);
    private static final PartyGroupType YEAR_GROUP = new PartyGroupType(YEAR_GROUP_TYPE_NAME, STUDENT_GROUP);
    private static final PartyGroupType YEAR_GROUP_COHORT = new PartyGroupType(YEAR_GROUP_COHORT_TYPE_NAME, STUDENT_GROUP);

    // Relationship Types
    private static final PartyRoleRelationshipType EMPLOYMENT_RELATIONSHIP_TYPE = new PartyRoleRelationshipType(EMPLOYMENT_RELATIONSHIP_TYPE_NAME);
    private static final PartyRoleRelationshipType PASTORAL_CARE_RELATIONSHIP_TYPE = new PartyRoleRelationshipType(PASTORAL_CARE_SERVICE_ROLE_TYPE);
    private static final PartyRelationshipType MEMBERSHIP = new PartyRelationshipType(MEMBERSHIP_RELATIONSHIP_TYPE_NAME);
    private static final PartyRelationshipType YEAR_GROUP_MEMBERSHIP = new PartyRelationshipType(YEAR_GROUP_MEMBERSHIP_TYPE_NAME).setParentType(MEMBERSHIP);

    // Asset Type
    private static final AssetType PREMISES = new AssetType(PREMISES_ASSET_TYPE_NAME, false, false, null);
    private static final AssetType LEARNING_SPACE = new AssetType(LEARNING_SPACE_ASSET_TYPE_NAME, false, false, PREMISES);
    private static final AssetType CLASS_ROOM = new AssetType(CLASS_ROOM_ASSET_TYPE_NAME, false, false, LEARNING_SPACE);
    // AssetGroupType
    private static final AssetGroupType BUILDING = new AssetGroupType(BUILDING_ASSET_TYPE_NAME);
    private static final AssetGroupType FLOOR = new AssetGroupType(FLOOR_OF_BUILDING_ASSET_TYPE_NAME);
    private static final AssetGroupType CAMPUS = new AssetGroupType(CAMPUS_ASSET_GROUP_TYPE_NAME);



    public CoreTypes(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public static int getLevel(ServiceProductCategory serviceProductCategory) {
        String parentName = serviceProductCategory.getName();
        int colonPosition = parentName.indexOf(":");
        return Integer.parseInt(parentName.substring(0, colonPosition));
    }

    public void run() {
        Transaction tx = null;

        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            session.persist(DIVISION);
            session.persist(DEPARTMENT);
            session.persist(EMPLOYMENT_RELATIONSHIP_TYPE);
            session.persist(PREMISES);
            session.persist(LEARNING_SPACE);
            session.persist(CLASS_ROOM);
            session.persist(BUILDING);
            session.persist(FLOOR);
            session.persist(CAMPUS);
            session.persist(MEMBERSHIP);
            session.persist(YEAR_GROUP_MEMBERSHIP);
            session.persist(PASTORAL_CARE_RELATIONSHIP_TYPE);

            session.persist(STUDENT_GROUP);
            session.persist(YEAR_GROUP);
            session.persist(YEAR_GROUP_COHORT);

            // Service Product Category Types
            ServiceProductCategoryType.Builder catTypeBuilder = new ServiceProductCategoryType.Builder(session);
            ServiceProductCategoryType education = catTypeBuilder.setName(EDUCATION_TYPE_NAME).build();
            ServiceProductCategoryType caring = catTypeBuilder.setName(CARING_CATEGORY_TYPE_NAME).build();
            ServiceProductCategoryType academicYear = catTypeBuilder.setName(ACADEMIC_YEAR_NAME).setParentType(education).build();
            ServiceProductCategoryType academicSubject = catTypeBuilder.setName(ACADEMIC_SUBJECT_TYPE_NAME).build();

            // Service Product Category
            ServiceProductCategory STUDENT_SUPPORT = new ServiceProductCategory(STUDENT_SUPPORT_SERVICE_CATEGORY_NAME, caring);
            ServiceProductCategory CAROUSEL_TEACHING = new ServiceProductCategory(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, education);
            ServiceProductCategory teaching = new ServiceProductCategory(TEACHING_NAME, education);

            // Service Product Types
             ServiceProductType secondarySchoolTeaching = new ServiceProductType.Builder(session)
                     .setServiceProductCategory(teaching)
                     .setName(SECONDARY_SCHOOL_SERVICE_PRODUCT_TYPE_NAME)
                     .build();

//             ServiceProductType CAROUSEL_PRODUCT_TYPE = new ServiceProductType.Builder(session)
//                     .setName(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)
//                     .setServiceProductCategory(CAROUSEL_TEACHING)
//                     .build();

//            Role Types
             ServiceRoleType TEACHER = new ServiceRoleType(EDUCATION_TYPE_NAME, teaching);
             ServiceRoleType TUTOR_GROUP = new ServiceRoleType(TUTOR_GROUP_ROLE_TYPE_NAME, teaching).setParentType(TEACHER);

             ServiceRoleType PASTORAL_CARE = new ServiceRoleType(PASTORAL_CARE_SERVICE_ROLE_TYPE, STUDENT_SUPPORT);
             ServiceRoleType FORM_GROUP = new ServiceRoleType(FORM_GROUP_ROLE_TYPE_NAME, STUDENT_SUPPORT).setParentType(PASTORAL_CARE);

            session.persist(TEACHER);
            session.persist(CAROUSEL_TEACHING);
//            session.persist(CAROUSEL_PRODUCT_TYPE);
            session.persist(teaching);
            session.persist(secondarySchoolTeaching);


            session.persist(PASTORAL_CARE);
            session.persist(FORM_GROUP);
            session.persist(TUTOR_GROUP);

            compileSubjects(session, academicSubject);

            compileYears(session, academicYear);

            session.flush();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }




    }

    private void compileYears(Session session, ServiceProductCategoryType academicYear) {
        List<ServiceProductCategory> allYears = new ArrayList<>();
        allYears.add(new ServiceProductCategory(KS_3_YEAR_7, academicYear));
        allYears.add(new ServiceProductCategory(KS_3_YEAR_8, academicYear));
        allYears.add(new ServiceProductCategory(KS_3_YEAR_9, academicYear));
        allYears.add(new ServiceProductCategory(GCSE_YEAR_10, academicYear));
        allYears.add(new ServiceProductCategory(GCSE_YEAR_11, academicYear));
        allYears.add(new ServiceProductCategory(A_LEVEL_YEAR_12, academicYear));
        allYears.add(new ServiceProductCategory(A_LEVEL_YEAR_13, academicYear));
        allYears.forEach(session::persist);
    }

    private void compileSubjects(Session session, ServiceProductCategoryType academicSubject) {
        List<ServiceProductCategory> allSubjects = new ArrayList<>();
        allSubjects.add(new ServiceProductCategory(ART, academicSubject));
        allSubjects.add(new ServiceProductCategory(BIOLOGY, academicSubject));
        allSubjects.add(new ServiceProductCategory(CHEMISTRY, academicSubject));
        allSubjects.add(new ServiceProductCategory(CLASSICAL_CIV, academicSubject));
        allSubjects.add(new ServiceProductCategory(COMPUTING, academicSubject));
        allSubjects.add(new ServiceProductCategory(DESIGN_AND_T, academicSubject));
        allSubjects.add(new ServiceProductCategory(ECONOMICS, academicSubject));
        allSubjects.add(new ServiceProductCategory(ENGLISH, academicSubject));
        allSubjects.add(new ServiceProductCategory(FORM_PERIOD, academicSubject));
        allSubjects.add(new ServiceProductCategory(FRENCH, academicSubject));
        allSubjects.add(new ServiceProductCategory(GAMES, academicSubject));
        allSubjects.add(new ServiceProductCategory(GEOGRAPHY, academicSubject));
        allSubjects.add(new ServiceProductCategory(GERMAN, academicSubject));
        allSubjects.add(new ServiceProductCategory(GP, academicSubject));
        allSubjects.add(new ServiceProductCategory(HISTORY, academicSubject));
        allSubjects.add(new ServiceProductCategory(LATIN, academicSubject));
        allSubjects.add(new ServiceProductCategory(LEARNING_DEVELOPMENT, academicSubject));
        allSubjects.add(new ServiceProductCategory(MATHS, academicSubject));
        allSubjects.add(new ServiceProductCategory(MUSIC, academicSubject));
        allSubjects.add(new ServiceProductCategory(PE, academicSubject));
        allSubjects.add(new ServiceProductCategory(PHILOSOPHY, academicSubject));
        allSubjects.add(new ServiceProductCategory(PHYSICS, academicSubject));
        allSubjects.add(new ServiceProductCategory(RS, academicSubject));
        allSubjects.add(new ServiceProductCategory(REGISTRATION, academicSubject));
        allSubjects.forEach(session::persist);
    }
}
