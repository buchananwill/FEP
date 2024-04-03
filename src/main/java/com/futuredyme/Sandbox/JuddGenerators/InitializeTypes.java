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
