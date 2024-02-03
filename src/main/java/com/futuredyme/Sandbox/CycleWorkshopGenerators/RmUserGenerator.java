package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;

import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import org.hibernate.Session;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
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
import static com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants.BRONZE_SERVICE;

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
        List<ServiceProductSeriesSchema> allServiceProductSeriesSchemas = HibernateQuery.findAllServiceProductSeriesSchemas(session);

        Map<KnowledgeDomain, List<ServiceProductSeriesSchema>> collect = allServiceProductSeriesSchemas.stream().collect(Collectors.groupingBy(spss -> spss.getServiceProductType().getKnowledgeDomain()));

        KnowledgeDomain bikes = HibernateQuery.findKnowledgeDomainById(session, 1L);
        KnowledgeDomain eBikes = HibernateQuery.findKnowledgeDomainById(session, 2L);

        int numberOfSchemas = allServiceProductSeriesSchemas.size();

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

        Function<Asset, ServiceProductSeriesSchema> schemaSupplier = (asset) -> {
            AssetType assetType = asset.getAssetType();
            KnowledgeDomain knowledgeDomain;
            if (assetType.equals(bicycle))
                knowledgeDomain = bikes;
            else knowledgeDomain = eBikes;
            List<ServiceProductSeriesSchema> serviceProductSeriesSchemas = collect.get(knowledgeDomain);
            if (serviceProductSeriesSchemas == null) throw new IllegalArgumentException("Couldn't find any schemas.");
            int nextInt = random.nextInt(0, serviceProductSeriesSchemas.size());
            return serviceProductSeriesSchemas.get(nextInt);
        };
        assetList.forEach(session::persist);
        List<WorkshopTask> workshopTaskList = assetList.stream()
                .map(asset -> new WorkshopTask(fourWeeksFromNow, schemaSupplier.apply(asset), asset, partyUserRoleMap.get(asset.getOwner())))
                .toList();



        workshopTaskList.forEach(session::persist);
//        List<WorkshopTask> workshopTaskList2 = assetList.stream()
//                .map(asset -> new WorkshopTask(fourWeeksFromNow, allServiceProductSeriesSchemas.get(random.nextInt(0, numberOfSchemas)), asset, partyUserRoleMap.get(asset.getOwner())))
//                .toList();
//        workshopTaskList2.forEach(session::persist);
    }
}
