package com.futuredyme.Sandbox.CoreTypes;

public class AcademicConstants {

    public static final String ACADEMIC_YEAR = "Academic Year";
    public static final String CAROUSEL_SERVICE_PRODUCT_TYPE = "Carousel";
    public static final String EDUCATION_TYPE_NAME = "Education";
    public static final String ACADEMIC_SUBJECT = "Academic Subject";
    public static final String PASTORAL_CARE_SERVICE_ROLE_TYPE = "Pastoral Care";
    public static final String STUDENT_SUPPORT_CATEGORY_NAME = "Student Support";
    public static final String LESSON_SERVICE_PRODUCT_TYPE_NAME = "Lesson";
    public static final String SECONDARY_SCHOOL = "Secondary School";
    public static final String TEACHING = "Teaching";
    public static final String PASTORAL_SUPPORT = "Pastoral Support";

    // Academic Years
    public static final String KS_3_YEAR_7 = "7: KS3";
    public static final String KS_3_YEAR_8 = "8: KS3";
    public static final String KS_3_YEAR_9 = "9: KS3";
    public static final String GCSE_YEAR_10 = "10: GCSE";
    public static final String GCSE_YEAR_11 = "11: GCSE";
    public static final String A_LEVEL_YEAR_12 = "12: A-Level";
    public static final String A_LEVEL_YEAR_13 = "13: A-Level";

    public static String[] ACADEMIC_YEARS = {
            KS_3_YEAR_7,
            KS_3_YEAR_8,
            KS_3_YEAR_9,
            GCSE_YEAR_10,
            GCSE_YEAR_11,
            A_LEVEL_YEAR_12,
            A_LEVEL_YEAR_13
    };
    public static final Integer YEAR_7 = 7;
    public static final Integer YEAR_8 = 8;
    public static final Integer YEAR_9 = 9;
    public static final Integer YEAR_10 = 10;
    public static final Integer YEAR_11 = 11;
    public static final Integer YEAR_12 = 12;
    public static final Integer YEAR_13 = 13;

    // Subjects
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
    public static final String[] SUBJECTS = {
            ART,
            BIOLOGY,
            CHEMISTRY,
            CLASSICAL_CIV,
            COMPUTING,
            DESIGN_AND_T,
            ECONOMICS,
            ENGLISH,
            FORM_PERIOD,
            FRENCH,
            GAMES,
            GEOGRAPHY,
            GERMAN,
            GP,
            HISTORY,
            LATIN,
            LEARNING_DEVELOPMENT,
            MUSIC,
            MATHS,
            PE,
            PHILOSOPHY,
            PHYSICS,
            RS,
            REGISTRATION
    };
    public static final String EDUCATIONAL_CATEGORY_TYPE = "Educational";
    public static final String EARLY_YEARS = "Early Years";
    public static final String PRIMARY = "Primary";
    public static final String SECONDARY = "Secondary";
    public static final String FURTHER = "Further";
    public static final String HIGHER = "Higher";
    public static final String SUPPORT_LEVEL = "Support Level";
    public static final String TUTOR_GROUP = "Tutor Group";
    public static final String SECONDARY_SCHOOL_TEACHING = "Secondary School Teaching";
    public static final String SUPPORT_TYPE = "Support Type";
    public static final String ACADEMIC = "Academic";
    public static final String PSHE = "PSHE";
    public static final String CURRICULUM = "Curriculum";
    public static final String UK_EDUCATION_SYSTEM = "UK Education System";
    public static final String STAGE = "Stage";
    public static final int ENTRY_YEAR_AT_SECONDARY_UK = 7;
    public static final int LOWER_SCHOOL_TUTOR_GROUP_SIZE = 30;
    public static final int ELECTIVES_TUTOR_GROUP_SIZE = 25;
    public static final String GENERAL = "General";
    public static final String SERVICEREQUIREMENT_TABLE_NAME = "service_requirement";
    public static final String SERVICEREQUIREMENT_COLUMN_ID_NAME = "id";
    public static final String SERVICECOMPETENCY_TABLE_NAME = "service_competency";
    public static final String SERVICECOMPETENCY_COLUMN_ID_NAME = "id";
    public static final String SERVICECOMPETENCY_COLUMN_COMPETENCYRATING_NAME = "competency_rating";
    public static final String PERSONNAMEJOIN_TABLE_NAME = "person_name_join";
    public static final String SERVICEPRODUCTCYCLEMETRIC_COLUMN_ID_NAME = "id";
    public static final String SERVICEPRODUCTCYCLEMETRIC_COLUMN_INFINITYCOSTCOUNT_NAME = "infinity_cost_count";
    public static final String SERVICEPRODUCTCYCLEMETRIC_TABLE_NAME = "service_product_cycle_metric";
    public static final String QUEUETREEMETRIC_COLUMN_ID_NAME = "id";
    public static final String QUEUETREEMETRIC_COLUMN_NODENUMBER_NAME = "node_number";
    public static final String SERVICE_PRODUCT_CYCLE_NODE_METRIC_COLUMN_ID_NAME = "id";
    public static final String QUEUETREENODE_COLUMN_TASKSIZE_NAME = "task_size";
    public static final String QUEUETREENODE_COLUMN_DEGREEOFNESTING_NAME = "degree_of_nesting";
    public static final String SERVICEPRODUCTCYCLENODELINK_TABLE_NAME = "service_product_cycle_node_link";
    public static final String QUEUETREENODE_COLUMN_SUCCESSCOUNT_NAME = "success_count";
    public static final String QUEUETREENODE_COLUMN_FAILURECOUNT_NAME = "failure_count";
    public static final String QUEUETREENODE_TABLE_NAME = "queue_tree_node";
    public static final String BUILDMETRIC_COLUMN_ID_NAME = "id";
    public static final String BUILDMETRIC_COLUMN_SUCCESS_NAME = "success";
    public static final String BUILDMETRIC_COLUMN_TOTALAUCTIONS_NAME = "total_auctions";
    public static final String BUILDMETRIC_COLUMN_FINALSTATE_NAME = "final_state";
    public static final String SERVICEPRODUCTCYCLENODELINK_COLUMN_SERVICEPRODUCTCYCLETOSTRING_NAME = "service_product_cycle_to_string";
    public static final String SERVICEPRODUCTCYCLEINFINITYCOUNT_COLUMN_OVERALLCOSTCOUNT_NAME = "overall_cost_count";
    public static final String SERVICEPRODUCTCYCLEINFINITYCOUNT_COLUMN_FINITECOSTCOUNT_NAME = "finite_cost_count";
    public static final String BUILDMETRIC_COLUMN_ID_NAME1 = "id";
    public static final String QUEUETREENODE_COLUMN_ID_NAME = "id";


}
