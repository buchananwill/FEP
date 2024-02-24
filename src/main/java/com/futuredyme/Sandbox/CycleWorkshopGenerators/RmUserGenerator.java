package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTask;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Party.Person;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Asset.AssetType;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import org.hibernate.Session;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants.BICYCLES;

@Component
@Profile("init")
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
        List<Person> people = Utils.generatePersons(100, randomNameGenerator);
        people.forEach(session::persist);
        ServiceCategory bikeServices = session.createSelectionQuery("from ServiceCategory sc " +
                        "where sc.name = :bikeServices", ServiceCategory.class)
                .setParameter("bikeServices", BICYCLES)
                .getSingleResult();
        List<WorkProjectSeriesSchema> allWorkProjectSeriesSchemas = Find.findAllServiceProductSeriesSchemas(session);

        Map<KnowledgeDomain, List<WorkProjectSeriesSchema>> collect = allWorkProjectSeriesSchemas.stream().collect(Collectors.groupingBy(spss -> spss.getWorkTaskType().getKnowledgeDomain()));

        KnowledgeDomain bikes = Find.findKnowledgeDomainById(session, 1L);
        KnowledgeDomain eBikes = Find.findKnowledgeDomainById(session, 2L);

        int numberOfSchemas = allWorkProjectSeriesSchemas.size();

        List<UserRole> userRoles = people.stream().map(person -> new UserRole(bikeServices, person).setName(WorkshopConstants.CUSTOMER)).toList();
        userRoles.forEach(session::persist);
        Map<Party, UserRole> partyUserRoleMap = userRoles.stream().collect(Collectors.toMap(
                UserRole::getParty,
                userRole -> userRole
        ));
//        LocalDateTime twoWeeksFromNow = LocalDateTime.now().plusHours(24 * 14);
        LocalDateTime fourWeeksFromNow = LocalDateTime.now().plusHours(24 * 28);
        AssetType bicycle = new AssetType(WorkshopConstants.BICYCLE, true, false, null);
        AssetType eBicycle = new AssetType(WorkshopConstants.E_BICYCLE, true, false, null);
        Supplier<AssetType> randomAssetType = () -> {
            Integer nextInt = random.nextInt(0, 10);
            if (nextInt == 0) return eBicycle;
            return bicycle;
        };
        List<Asset> assetList = userRoles.stream().map(
                userRole -> {
                    AssetType assetType = randomAssetType.get();
                    return new Asset(
                            userRole.getParty().getName() + " - " + assetType.getName(),
                            assetType,
                            userRole.getParty());
                }
        ).toList();

        Function<Asset, WorkProjectSeriesSchema> schemaSupplier = (asset) -> {
            AssetType assetType = asset.getAssetType();
            KnowledgeDomain knowledgeDomain;
            if (assetType.equals(bicycle))
                knowledgeDomain = bikes;
            else knowledgeDomain = eBikes;
            List<WorkProjectSeriesSchema> workProjectSeriesSchemas = collect.get(knowledgeDomain);
            if (workProjectSeriesSchemas == null) throw new IllegalArgumentException("Couldn't find any schemas.");
            int nextInt = random.nextInt(0, workProjectSeriesSchemas.size());
            return workProjectSeriesSchemas.get(nextInt);
        };




        assetList.forEach(session::persist);
        List<WorkTask> workTaskList = assetList.stream()
                .map(asset -> new WorkTask(fourWeeksFromNow, schemaSupplier.apply(asset), asset, partyUserRoleMap.get(asset.getOwner())))
                .toList();



        workTaskList.forEach(session::persist);
//        List<WorkshopTask> workshopTaskList2 = assetList.stream()
//                .map(asset -> new WorkshopTask(fourWeeksFromNow, allServiceProductSeriesSchemas.get(random.nextInt(0, numberOfSchemas)), asset, partyUserRoleMap.get(asset.getOwner())))
//                .toList();
//        workshopTaskList2.forEach(session::persist);
    }
}
