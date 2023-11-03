package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategoryType;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroupType;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationshipType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.HibernateDatabaseAccess;

public class CoreTypes {

    public static void main(String[] args) {
        HibernateDatabaseAccess.getDropAndCreateSession().inTransaction(session -> {
            session.persist(YEAR_GROUP);
            session.persist(DIVISION);
            session.persist(DEPARTMENT);
            session.persist(SECONDARY_SCHOOL_TEACHING);
            session.persist(EMPLOYMENT_RELATIONSHIP_TYPE);
            session.persist(TEACHING);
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
            session.flush();
        });
    }

    // Strings
    public static final String ACADEMIC_LEVEL_NAME = "Academic Level";
    public static final String BUILDING_ASSET_TYPE_NAME = "Building";
    public static final String CAMPUS_ASSET_GROUP_TYPE_NAME = "Campus";
    public static final String CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME = "Carousel";
    public static final String CLASS_ROOM_ASSET_TYPE_NAME = "Class Room";
    public static final String DEPARTMENT_TYPE_NAME = "Department";
    public static final String EDUCATION_SERVICE_ROLE_TYPE = "Education";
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
    public static final String YEAR_GROUP_TYPE_NAME = "Year Group";

    // Party Types
    private static final PartyGroupType YEAR_GROUP = new PartyGroupType(YEAR_GROUP_TYPE_NAME);
    private static final PartyGroupType DIVISION = new PartyGroupType(ORGANISATION_DIVISION_GROUP_TYPE_NAME);
    private static final PartyGroupType DEPARTMENT = new PartyGroupType(DEPARTMENT_TYPE_NAME);



    // Relationship Types
    private static final PartyRoleRelationshipType EMPLOYMENT_RELATIONSHIP_TYPE = new PartyRoleRelationshipType(EMPLOYMENT_RELATIONSHIP_TYPE_NAME);

    // Service Product Category Types
    private static final ServiceProductCategoryType TEACHING = new ServiceProductCategoryType(TEACHING_NAME);

    // Service Product Category
    private static final ServiceProductCategory CAROUSEL_TEACHING = new ServiceProductCategory(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, TEACHING);
    private static final ServiceProductCategory SECONDARY_SCHOOL_TEACHING = new ServiceProductCategory(SECONDARY_SCHOOL_SERVICE_PRODUCT_CATEGORY_NAME, TEACHING);

    // Role Types
    private static final ServiceRoleType EDUCATION = new ServiceRoleType(EDUCATION_SERVICE_ROLE_TYPE, SECONDARY_SCHOOL_TEACHING);
    // Service Product Types
    private static final ServiceProductType CAROUSEL_PRODUCT_TYPE = new ServiceProductType(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, CAROUSEL_TEACHING);
    private static final ServiceProductType LESSON = new ServiceProductType(LESSON_SERVICE_PRODUCT_TYPE_NAME, SECONDARY_SCHOOL_TEACHING);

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
}
