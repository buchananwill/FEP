package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

@org.springframework.stereotype.Component
@Profile("init-judd")
public class HierarchyTestGenerator implements Consumer<Session> {

    private static String workbookPath = "D:\\Coding\\FEP\\Other Resources\\organization hierarchy.xlsx";

    private final Logger logger = LoggerFactory.getLogger(HierarchyTestGenerator.class);

    private XssfReadWrite workbookReader;
    private Map<String, Organization> organizationMap;

    @Bean
    public static HierarchyTestGenerator getInstance() {
        return new HierarchyTestGenerator();
    }

    public HierarchyTestGenerator() {

    }

    @Override
    public void accept(Session session) {
        try {
            workbookReader = XssfReadWrite.openWorkBook(workbookPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        OrganizationType studentGroupType = Find.findUniquelyNamedEntityByName(session, PartyTypes.STUDENT_USER_ROLE_NAME, OrganizationType.class);
        OrganizationType yearGroupCohort = Find.findUniquelyNamedEntityByName(session, PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME, OrganizationType.class);
        PartyRelationshipType memberShip = Find.findUniquelyNamedEntityByName(session, PartyTypes.MEMBERSHIP_RELATIONSHIP_TYPE_NAME, PartyRelationshipType.class);

        organizationMap = new HashMap<>();
        List<List<String>> allRowsAsStrings = workbookReader.getAllRowsAsStrings(0);
        int size = allRowsAsStrings.size();

        List<String> organizationNames = new ArrayList<>();



        for (int i = 1; i < size; i++) {
            String s = allRowsAsStrings.get(i).get(0);
            organizationMap.put(s, new Organization(s, studentGroupType));
            organizationNames.add(s);
        }
        organizationMap.values().forEach(session::persist);

        for (int i = 1; i < size; i++) {

            String orgName = organizationNames.get(i-1);
            String membershipList = allRowsAsStrings.get(i).get(1);

            if (membershipList == null || membershipList.isEmpty()) continue;
            List<String> parentOrgList = getList(membershipList);

            Organization organization = organizationMap.get(orgName);

            for (String parentOrg : parentOrgList) {
                Organization parent = organizationMap.get(parentOrg);
                organization.attachToParent(parent);
            }






        }

        organizationMap.values().stream().map(Organization::getAllClosures).flatMap(List::stream).forEach(session::persist);

        session.flush();

    }

    @NotNull
    private static List<String> getList(String csvString) {
        return Arrays.stream(csvString.split(",")).map(String::trim).toList();
    }
}
