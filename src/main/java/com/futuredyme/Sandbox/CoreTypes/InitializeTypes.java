package com.futuredyme.Sandbox.CoreTypes;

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
public class InitializeTypes {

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
    private static final PartyRoleRelationshipType EMPLOYMENT_RELATIONSHIP_TYPE = new PartyRoleRelationshipType(PartyTypes.EMPLOYMENT_RELATIONSHIP_TYPE_NAME);
    private static final PartyRoleRelationshipType PASTORAL_CARE_RELATIONSHIP_TYPE = new PartyRoleRelationshipType(AcademicTypes.PASTORAL_CARE_SERVICE_ROLE_TYPE);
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
            ServiceProductCategoryType education = catTypeBuilder.setName(AcademicTypes.EDUCATION_TYPE_NAME).build();
            ServiceProductCategoryType caring = catTypeBuilder.setName(AcademicTypes.CARING_CATEGORY_TYPE_NAME).build();
            ServiceProductCategoryType academicYear = catTypeBuilder.setName(AcademicTypes.ACADEMIC_YEAR_NAME).setParentType(education).build();
            ServiceProductCategoryType academicSubject = catTypeBuilder.setName(AcademicTypes.ACADEMIC_SUBJECT_TYPE_NAME).build();

            // Service Product Category
            ServiceProductCategory STUDENT_SUPPORT = new ServiceProductCategory(AcademicTypes.STUDENT_SUPPORT_SERVICE_CATEGORY_NAME, caring);
            ServiceProductCategory CAROUSEL_TEACHING = new ServiceProductCategory(AcademicTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, education);
            ServiceProductCategory teaching = new ServiceProductCategory(AcademicTypes.TEACHING_NAME, education);

            // Service Product Types
             ServiceProductType secondarySchoolTeaching = new ServiceProductType.Builder(session)
                     .setServiceProductCategory(teaching)
                     .setName(AcademicTypes.SECONDARY_SCHOOL_SERVICE_PRODUCT_TYPE_NAME)
                     .build();

//            Role Types
             ServiceRoleType TEACHER = new ServiceRoleType(AcademicTypes.EDUCATION_TYPE_NAME, teaching);
             ServiceRoleType TUTOR_GROUP = new ServiceRoleType(PartyTypes.TUTOR_GROUP_ROLE_TYPE_NAME, teaching).setParentType(TEACHER);

             ServiceRoleType PASTORAL_CARE = new ServiceRoleType(AcademicTypes.PASTORAL_CARE_SERVICE_ROLE_TYPE, STUDENT_SUPPORT);
             ServiceRoleType FORM_GROUP = new ServiceRoleType(PartyTypes.FORM_GROUP_ROLE_TYPE_NAME, STUDENT_SUPPORT).setParentType(PASTORAL_CARE);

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
        allYears.add(new ServiceProductCategory(AcademicTypes.KS_3_YEAR_7, academicYear));
        allYears.add(new ServiceProductCategory(AcademicTypes.KS_3_YEAR_8, academicYear));
        allYears.add(new ServiceProductCategory(AcademicTypes.KS_3_YEAR_9, academicYear));
        allYears.add(new ServiceProductCategory(AcademicTypes.GCSE_YEAR_10, academicYear));
        allYears.add(new ServiceProductCategory(AcademicTypes.GCSE_YEAR_11, academicYear));
        allYears.add(new ServiceProductCategory(AcademicTypes.A_LEVEL_YEAR_12, academicYear));
        allYears.add(new ServiceProductCategory(AcademicTypes.A_LEVEL_YEAR_13, academicYear));
        allYears.forEach(session::persist);
    }

    private void compileSubjects(Session session, ServiceProductCategoryType academicSubject) {
        List<ServiceProductCategory> allSubjects = new ArrayList<>();
        allSubjects.add(new ServiceProductCategory(AcademicTypes.ART, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.BIOLOGY, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.CHEMISTRY, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.CLASSICAL_CIV, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.COMPUTING, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.DESIGN_AND_T, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.ECONOMICS, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.ENGLISH, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.FORM_PERIOD, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.FRENCH, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.GAMES, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.GEOGRAPHY, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.GERMAN, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.GP, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.HISTORY, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.LATIN, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.LEARNING_DEVELOPMENT, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.MATHS, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.MUSIC, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.PE, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.PHILOSOPHY, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.PHYSICS, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.RS, academicSubject));
        allSubjects.add(new ServiceProductCategory(AcademicTypes.REGISTRATION, academicSubject));
        allSubjects.forEach(session::persist);
    }
}
