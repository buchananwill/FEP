package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductCategoryType;
import com.futuredyme.Data.Generic.Services.ServiceProductGroupType;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.HibernateDatabaseAccess;

public class CoreTypes {

    public static final int ENTRY_YEAR_AT_SECONDARY_UK = 7;
    public static final int LOWER_SCHOOL_TUTOR_GROUP_SIZE = 30;
    public static final int ELECTIVES_TUTOR_GROUP_SIZE = 25;

    // Strings
    public static final String FORM_GROUP_MEMBERSHIP_ROLE_RELATIONSHIP_NAME = "Form group membership.";
    public static final String ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX = "Entry Year";
    public static final String ACADEMIC_LEVEL_NAME = "Academic Level";
    public static final String BUILDING_ASSET_TYPE_NAME = "Building";
    public static final String CAMPUS_ASSET_GROUP_TYPE_NAME = "Campus";
    public static final String CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME = "Carousel";
    public static final String CLASS_ROOM_ASSET_TYPE_NAME = "Class Room";
    public static final String DEPARTMENT_TYPE_NAME = "Department";
    public static final String EDUCATION_SERVICE_ROLE_TYPE = "Education";
    public static final String PASTORAL_CARE_SERVICE_ROLE_TYPE = "Pastoral Care";
    public static final String STUDENT_SUPPORT_SERVICE_CATEGORY_NAME = "Student Support";
    public static final String EMPLOYMENT_RELATIONSHIP_TYPE_NAME = "Employment";
    public static final String FACULTY_GROUP_NAME = "Faculty";
    public static final String FLOOR_OF_BUILDING_ASSET_TYPE_NAME = "Floor";
    public static final String LEARNING_SPACE_ASSET_TYPE_NAME = "Learning Space";
    public static final String LESSON_SERVICE_PRODUCT_TYPE_NAME = "Lesson";
    public static final String ORGANISATION_DIVISION_GROUP_TYPE_NAME = "Division";
    public static final String PREMISES_ASSET_TYPE_NAME = "Premises";
    public static final String SECONDARY_SCHOOL_SERVICE_PRODUCT_CATEGORY_NAME = "Secondary School";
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
    // Service Product Category Types
    private static final ServiceProductCategoryType TEACHING = new ServiceProductCategoryType(TEACHING_NAME);
    // Service Product Category
    private static final ServiceProductCategory CAROUSEL_TEACHING = new ServiceProductCategory(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, TEACHING);
    // Service Product Types
    private static final ServiceProductType CAROUSEL_PRODUCT_TYPE = new ServiceProductType(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, CAROUSEL_TEACHING);
    private static final ServiceProductCategory SECONDARY_SCHOOL_TEACHING = new ServiceProductCategory(SECONDARY_SCHOOL_SERVICE_PRODUCT_CATEGORY_NAME, TEACHING);
    // Role Types
    private static final ServiceRoleType EDUCATION = new ServiceRoleType(EDUCATION_SERVICE_ROLE_TYPE, SECONDARY_SCHOOL_TEACHING);
    private static final ServiceRoleType TUTOR_GROUP = new ServiceRoleType(TUTOR_GROUP_ROLE_TYPE_NAME, SECONDARY_SCHOOL_TEACHING).setParentType(EDUCATION);
    private static final ServiceProductType LESSON = new ServiceProductType(LESSON_SERVICE_PRODUCT_TYPE_NAME, SECONDARY_SCHOOL_TEACHING);
    private static final ServiceProductCategoryType CARING = new ServiceProductCategoryType(CARING_CATEGORY_TYPE_NAME);
    public static final ServiceProductCategory STUDENT_SUPPORT = new ServiceProductCategory(STUDENT_SUPPORT_SERVICE_CATEGORY_NAME, CARING);
    private static final ServiceRoleType PASTORAL_CARE = new ServiceRoleType(PASTORAL_CARE_SERVICE_ROLE_TYPE, STUDENT_SUPPORT);
    private static final ServiceRoleType FORM_GROUP = new ServiceRoleType(FORM_GROUP_ROLE_TYPE_NAME, STUDENT_SUPPORT).setParentType(PASTORAL_CARE);
    // Service Product Group Type
    private static final ServiceProductGroupType ACADEMIC_LEVEL = new ServiceProductGroupType(ACADEMIC_LEVEL_NAME);
    // Asset Type
    private static final AssetType PREMISES = new AssetType(PREMISES_ASSET_TYPE_NAME, false, false, null);
    private static final AssetType LEARNING_SPACE = new AssetType(LEARNING_SPACE_ASSET_TYPE_NAME, false, false, PREMISES);
    private static final AssetType CLASS_ROOM = new AssetType(CLASS_ROOM_ASSET_TYPE_NAME, false, false, LEARNING_SPACE);
    // AssetGroupType
    private static final AssetGroupType BUILDING = new AssetGroupType(BUILDING_ASSET_TYPE_NAME);
    private static final AssetGroupType FLOOR = new AssetGroupType(FLOOR_OF_BUILDING_ASSET_TYPE_NAME);
    private static final AssetGroupType CAMPUS = new AssetGroupType(CAMPUS_ASSET_GROUP_TYPE_NAME);

    public static void main(String[] args) {
        HibernateDatabaseAccess.getDropAndCreateSession().inTransaction(session -> {
            session.persist(DIVISION);
            session.persist(DEPARTMENT);
            session.persist(SECONDARY_SCHOOL_TEACHING);
            session.persist(EMPLOYMENT_RELATIONSHIP_TYPE);
            session.persist(TEACHING);
            session.persist(CARING);
            session.persist(EDUCATION);
            session.persist(CAROUSEL_TEACHING);
            session.persist(CAROUSEL_PRODUCT_TYPE);
            session.persist(LESSON);
            session.persist(ACADEMIC_LEVEL);
            session.persist(PREMISES);
            session.persist(LEARNING_SPACE);
            session.persist(CLASS_ROOM);
            session.persist(BUILDING);
            session.persist(FLOOR);
            session.persist(CAMPUS);
            session.persist(STUDENT_SUPPORT);
            session.persist(STUDENT_GROUP);
            session.persist(YEAR_GROUP);
            session.persist(YEAR_GROUP_COHORT);
            session.persist(PASTORAL_CARE);
            session.persist(FORM_GROUP);
            session.persist(TUTOR_GROUP);
            session.persist(MEMBERSHIP);
            session.persist(YEAR_GROUP_MEMBERSHIP);
            session.persist(PASTORAL_CARE_RELATIONSHIP_TYPE);
            session.flush();
        });
    }
}
