package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.GenericData.PhysicalEntities.Party.Organization;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetGroup;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.PremisesService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.GenericData.PhysicalEntities.TestPersistence.persistEntityList;

@Component
@Profile("init")
public class JuddVenueAssetCreation {

    private final SessionFactory sessionFactory;

    public static final String THE_JUDD_SCHOOL = "The Judd School";

    private AssetType classRoom;
    private  AssetType premises;
    private  AssetGroupType floor;
    private  AssetGroupType building;
    private  AssetGroupType campus;

        private Organization theSchool;

    public void run() {

        Session session = sessionFactory.openSession();
        Transaction tx = null;
        AssetGroup theJuddSchool = null;

        try {
            tx = session.beginTransaction();

        this.classRoom = PremisesService.getAssetType(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME);
        this.building = PremisesService.getAssetGroupType(session, AssetTypes.BUILDING_ASSET_TYPE_NAME);
        this.premises = PremisesService.getAssetType(session, AssetTypes.PREMISES_ASSET_TYPE_NAME);
        this.campus = PremisesService.getAssetGroupType(session, AssetTypes.CAMPUS_ASSET_GROUP_TYPE_NAME);
        this.floor = PremisesService.getAssetGroupType(session, AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);

            theSchool = new Organization();
            theSchool.setName("The Judd School");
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







            AssetGroup libraryBuilding = this.buildingBuilder("Guy Hands Library Building", libFloors, libRooms, session);
            AssetGroup cohenBuilding = this.buildingBuilder("Cohen Building", cohenFloors, cohenRooms, session);
            AssetGroup andrewJuddeBuilding = this.buildingBuilder("Andrew Judde Building", juddeFloors, juddeBuildingRooms, session);
            AssetGroup atwellBuilding = this.buildingBuilder("Laurence Atwell Building", atwellFloors, atwellRooms, session);
            AssetGroup lawtonsHouse = this.buildingBuilder("Lawtons House", lawtonsFloors, lawtonsRooms, session);
            AssetGroup dukeBuilding = this.buildingBuilder("Neville Duke Building", dukeFloors, dukeRooms, session);
            AssetGroup burtonMusicCentre = this.buildingBuilder("Sir Humphrey Burton Music Centre", burtonFloors, burtonMusicRooms, session);
            AssetGroup ashtonBuilding = this.buildingBuilder("Ashton Building", ashtonFloors, ashtonRooms, session);



            theJuddSchool = new AssetGroup(THE_JUDD_SCHOOL, this.premises, this.campus, List.of(libraryBuilding, cohenBuilding, andrewJuddeBuilding, atwellBuilding, lawtonsHouse, dukeBuilding, burtonMusicCentre, ashtonBuilding));
            session.persist(theJuddSchool);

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

            assets.addAll(theJuddSchool.getFlattenedAssetSet());

            assets.forEach(System.out::println);

            List<Asset> classrooms = assets.stream().filter(asset -> asset.getAssetType().equals(this.classRoom)).toList();

            classrooms.forEach(System.out::println);

            System.out.println("Total number of classrooms: " + classrooms.size());
        }


    }

    @NotNull
    private AssetGroup buildingBuilder(String name, List<String> libFloors, Stream<List<String>> streamOfFloorRoomLists, Session session) {
        List<List<Asset>> listFloorsRooms = streamOfFloorRoomLists.map(strings -> strings.stream().map(this::roomBuilder).toList()).toList();

        listFloorsRooms.forEach(list -> persistEntityList(session, list));

        List<AssetGroup> listFloors = new ArrayList<>();

        for (int i = 0; i < libFloors.size(); i++) {
            listFloors.add(floorBuilder(libFloors.get(i), listFloorsRooms.get(i)));
        }

        persistEntityList(session, listFloors);

        AssetGroup completedBuilding = buildingShellBuilder(name, listFloors);
        session.persist(completedBuilding);

        return completedBuilding;
    }

    public JuddVenueAssetCreation(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;


    }

    private Asset roomBuilder(String name) {
        return new Asset(name, this.classRoom, theSchool);
    }

    private AssetGroup floorBuilder(String name, List<Asset> roomList) {
        return new AssetGroup(name, this.premises, this.floor, roomList);
    }

    private AssetGroup buildingShellBuilder(String name, List<AssetGroup> floorList) {
        List<Asset> list = floorList.stream().map(AssetGroup::getFlattenedAssetSet).flatMap(Set::stream).toList();
        return new AssetGroup(name, this.premises, this.building, list);
    }

    private static List<String> roomNameListExtractor(String namesCSV) {
        return Arrays.stream(namesCSV.split(", ")).toList();
    }

    private static Stream<List<String>> createRoomStream(String... roomStrings) {
        return Arrays.stream(roomStrings).map(JuddVenueAssetCreation::roomNameListExtractor);
    }

    private static List<String> createFloorList(String floors) {
        return Arrays.stream(floors.split(",")).map(String::trim).collect(Collectors.toList());
    }


}
