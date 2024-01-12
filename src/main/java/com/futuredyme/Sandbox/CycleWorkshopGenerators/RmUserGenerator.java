package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;

import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import org.hibernate.Session;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants.BICYCLES;
import static com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants.BRONZE_BICYCLE_SERVICE;

@Component
public class RmUserGenerator implements Consumer<Session> {



    @Bean
    public static RmUserGenerator getRmUserGenerator() {
        return new RmUserGenerator();
    }

    public RmUserGenerator() {
    }

    @Override
    public void accept(Session session) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator(session);
        Random random = new Random();
        List<Person> people = Utils.generatePersons(10, randomNameGenerator);
        people.forEach(session::persist);
        ServiceCategory bikeServices = session.createSelectionQuery("from ServiceCategory sc " +
                        "where sc.name = :bikeServices", ServiceCategory.class)
                .setParameter("bikeServices", BICYCLES)
                .getSingleResult();
        List<ServiceProductSeriesSchema> allServiceProductSeriesSchemas = HibernateQuery.findAllServiceProductSeriesSchemas(session);

        int numberOfSchemas = allServiceProductSeriesSchemas.size();
        ServiceProductSeriesSchema bronzeBikeService = HibernateQuery.getUniquelyNamedEntityByName(session, BRONZE_BICYCLE_SERVICE, ServiceProductSeriesSchema.class);

        List<UserRole> userRoles = people.stream().map(person -> new UserRole(bikeServices, person).setName(WorkshopConstants.CUSTOMER)).toList();
        userRoles.forEach(session::persist);
        Map<Party, UserRole> partyUserRoleMap = userRoles.stream().collect(Collectors.toMap(
                UserRole::getParty,
                userRole -> userRole
        ));
        LocalDateTime twoWeeksFromNow = LocalDateTime.now().plusHours(24 * 14);
        LocalDateTime fourWeeksFromNow = LocalDateTime.now().plusHours(24 * 28);
        AssetType bicyle = new AssetType(WorkshopConstants.BICYCLE, true, false, null);
        List<Asset> assetList = userRoles.stream().map(
                userRole -> new Asset(
                        userRole.getParty().getName() + " - bicycle",
                        bicyle,
                        userRole.getParty())
        ).toList();
        assetList.forEach(session::persist);
        List<WorkshopTask> workshopTaskList = assetList.stream()
                .map(asset -> new WorkshopTask(twoWeeksFromNow, allServiceProductSeriesSchemas.get(random.nextInt(0, numberOfSchemas)), asset, partyUserRoleMap.get(asset.getOwner())))
                .toList();
        workshopTaskList.forEach(session::persist);
        List<WorkshopTask> workshopTaskList2 = assetList.stream()
                .map(asset -> new WorkshopTask(fourWeeksFromNow, allServiceProductSeriesSchemas.get(random.nextInt(0, numberOfSchemas)), asset, partyUserRoleMap.get(asset.getOwner())))
                .toList();
        workshopTaskList2.forEach(session::persist);
    }
}
