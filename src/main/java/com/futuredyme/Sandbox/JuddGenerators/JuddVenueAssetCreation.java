package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.ServiceLayers.Hibernate.Create.persistEntityList;

@Component
@Profile("init-judd")
public class JuddVenueAssetCreation {

    public static final String THE_JUDD_SCHOOL = "The Judd School";
    private final SessionFactory sessionFactory;
    private AssetType classRoom;
    private AssetType floor;
    private AssetType building;
    private AssetType campus;

    private Organization theSchool;
    private Asset theJuddSchool;


    public JuddVenueAssetCreation(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;


    }

    @Transactional
    public void run() {

        Session session = sessionFactory.openSession();
        Transaction tx = null;


        try {
            tx = session.beginTransaction();

            this.classRoom = Find.getAssetType(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME);
            this.building = Find.getAssetType(session, AssetTypes.BUILDING_ASSET_TYPE_NAME);
            this.campus = Find.getAssetType(session, AssetTypes.CAMPUS_ASSET_TYPE_NAME);
            this.floor = Find.getAssetType(session, AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);
            OrganizationType secondarySchoolOrgType = Find.findUniquelyNamedEntityByName(session, InitializeTypes.SECONDARY_SCHOOL, OrganizationType.class);

            theSchool = new Organization("The Judd School", secondarySchoolOrgType);

            session.persist(theSchool);

            Stream<List<String>> libRooms = createRoomStream("L01, L02, L03", "L11, L12, L13, L14, L15, PL5", "L21");

            Stream<List<String>> cohenRooms = createRoomStream("C01, C03", "C11, C12, C13", "C21, C22, C23, C24, C25", "C31, C32, C33");

            Stream<List<String>> juddeBuildingRooms = createRoomStream("CL3, CL4, CL2, CL1, Room 29, Room 28, Room 27, Room 26, Room 25, Drama", "PL3, PL4, PL2, PL1, Room 15, Room 13");

            Stream<List<String>> atwellRooms = createRoomStream("A01, A02, A03, A04", "A11, A12, A13, A14", "A21, A22, A23, A24");

            Stream<List<String>> lawtonsRooms = createRoomStream("W13, W14, W11, W12", "W22, W23, W24, W25, W26, W21");

            Stream<List<String>> dukeRooms = createRoomStream("D21, D22, D23, D24", "D11, D12, D13");

            Stream<List<String>> burtonMusicRooms = createRoomStream("B24, B23, B22, B21", "B11, B12, B13, B14");

            Stream<List<String>> ashtonRooms = createRoomStream("BL1, BL2, BL3, BL4, BL5");


            List<String> libFloors = createFloorList("Lower Ground Floor, Entrance Level, First Floor");
            List<String> cohenFloors = createFloorList("Lower Ground Floor, Entrance Level, First Floor, Second Floor");
            List<String> juddeFloors = createFloorList("Second Floor, Entrance Level");
            List<String> atwellFloors = createFloorList("Lower Ground Floor, Entrance Level, First Floor");
            List<String> lawtonsFloors = createFloorList("Entrance Level, First Floor");
            List<String> dukeFloors = createFloorList("First Floor, Entrance Level");
            List<String> burtonFloors = createFloorList("First Floor, Entrance Level");
            List<String> ashtonFloors = createFloorList("First Floor");


            Asset libraryBuilding = this.buildingBuilder("Guy Hands Library Building", libFloors, libRooms, session);
            Asset cohenBuilding = this.buildingBuilder("Cohen Building", cohenFloors, cohenRooms, session);
            Asset andrewJuddeBuilding = this.buildingBuilder("Andrew Judde Building", juddeFloors, juddeBuildingRooms, session);
            Asset atwellBuilding = this.buildingBuilder("Laurence Atwell Building", atwellFloors, atwellRooms, session);
            Asset lawtonsHouse = this.buildingBuilder("Lawtons House", lawtonsFloors, lawtonsRooms, session);
            Asset dukeBuilding = this.buildingBuilder("Neville Duke Building", dukeFloors, dukeRooms, session);
            Asset burtonMusicCentre = this.buildingBuilder("Sir Humphrey Burton Music Centre", burtonFloors, burtonMusicRooms, session);
            Asset ashtonBuilding = this.buildingBuilder("Ashton Building", ashtonFloors, ashtonRooms, session);

            List<Asset> assetList = List.of(libraryBuilding, cohenBuilding, andrewJuddeBuilding, atwellBuilding, lawtonsHouse, dukeBuilding, burtonMusicCentre, ashtonBuilding);

            theJuddSchool = new Asset(THE_JUDD_SCHOOL, this.campus, theSchool);

            Consumer<Asset> addToCampus = curryGraphBuilding(theJuddSchool);

            assetList.forEach(addToCampus);

            session.persist(theJuddSchool);

            Set<Asset> allNodes = theJuddSchool.getAllNodes();

            AssetRoleType classRoomRoleType = Find.findUniquelyNamedEntityByName(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, AssetRoleType.class);
            Map<Asset, AssetRole> assetRoles = new HashMap<>();

            session.persist(classRoomRoleType);
            List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleWorkTaskSuitabilities = new ArrayList<>();
            List<WorkTaskType> allWorkTaskTypes = Find.findAllWorkTaskTypes(session);
            for (WorkTaskType workTaskType : allWorkTaskTypes) {
                for (Asset asset : allNodes) {
                    if (asset.getType().equals(classRoom)) {
                        AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability = new AssetRoleTypeWorkTaskTypeSuitability(asset, classRoomRoleType, workTaskType);
                        assetRoleTypeWorkTaskTypeSuitability.setRating(4F);
                        assetRoleWorkTaskSuitabilities.add(assetRoleTypeWorkTaskTypeSuitability);
                        assetRoles.computeIfAbsent(asset, k -> new AssetRole(asset, String.format("%s %s", asset.getName(), classRoomRoleType.getName()), classRoomRoleType));
                    }

                }
            }
            assetRoles.values().forEach(session::persist);
            assetRoleWorkTaskSuitabilities.forEach(session::persist);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
        } finally {
            session.close();
        }

        if (theJuddSchool != null) {
            Comparator<Asset> assetComparator = Comparator.comparing(Asset::toString).thenComparing(Asset::hashCode);

            TreeSet<Asset> assets = new TreeSet<>(assetComparator);

            Set<Asset> assetSet = theJuddSchool.getAllClosures()
                    .stream()
                    .map(Closure::getNodes)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());

            assets.addAll(assetSet);

            assets.forEach(System.out::println);

            List<Asset> classrooms = assets.stream().filter(asset -> asset.getType().equals(this.classRoom)).toList();

            classrooms.forEach(System.out::println);

            System.out.println("Total number of classrooms: " + classrooms.size());
        }


    }

    private static Stream<List<String>> createRoomStream(String... roomStrings) {
        return Arrays.stream(roomStrings).map(JuddVenueAssetCreation::roomNameListExtractor);
    }

    private static List<String> createFloorList(String floors) {
        return Arrays.stream(floors.split(",")).map(String::trim).collect(Collectors.toList());
    }

    @NotNull
    private Asset buildingBuilder(String name, List<String> libFloors, Stream<List<String>> streamOfFloorRoomLists, Session session) {
        List<List<Asset>> listFloorsRooms = streamOfFloorRoomLists.map(strings -> strings.stream().map(this::roomBuilder).toList()).toList();

        listFloorsRooms.forEach(list -> persistEntityList(session, list));

        List<Asset> listFloors = new ArrayList<>();

        for (int i = 0; i < libFloors.size(); i++) {
            listFloors.add(floorBuilder(libFloors.get(i), listFloorsRooms.get(i)));
        }

        persistEntityList(session, listFloors);

        Asset completedBuilding = buildingShellBuilder(name, listFloors);
        session.persist(completedBuilding);

        return completedBuilding;
    }

    private Consumer<Asset> curryGraphBuilding(Asset asset) {
        return (childAsset) -> {
            childAsset.attachToParent(asset);
        };
    }

    private static List<String> roomNameListExtractor(String namesCSV) {
        return Arrays.stream(namesCSV.split(", ")).toList();
    }

    private Asset roomBuilder(String name) {
        return new Asset(name, this.classRoom, theSchool);
    }

    private Asset floorBuilder(String name, List<Asset> roomList) {
        Asset asset = new Asset(name, this.floor, theSchool);
        Consumer<Asset> assetConsumer = curryGraphBuilding(asset);
        roomList.forEach(assetConsumer);
        return asset;
    }

    private Asset buildingShellBuilder(String name, List<Asset> floorList) {
        Asset building = new Asset(name, this.building, theSchool);
        Consumer<Asset> addToBuilding = curryGraphBuilding(building);
        floorList.forEach(addToBuilding);
        return building;
//        List<Asset> list = floorList.stream().map(Asset::getAllClosures).flatMap(Collection::stream).map(AssetClosure::getNodes).flatMap(List::stream).distinct().toList();
    }


}
