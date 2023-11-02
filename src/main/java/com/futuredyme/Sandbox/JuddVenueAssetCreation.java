package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.Services.PremisesService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntitySource;

public class JuddVenueAssetCreation {

    public static final String THE_JUDD_SCHOOL = "The Judd School";

    private final AssetType classRoom;
    private final AssetType premises;
    private final AssetGroupType floor;
    private final AssetGroupType building;
    private final AssetGroupType campus;


    public static void main(String[] args) {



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

        SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory();
        AssetGroup theJuddSchool = null;

        Session session = updateSessionFactory.openSession();
        Transaction tx = null;
        JuddVenueAssetCreation juddVenueAssetCreation = new JuddVenueAssetCreation(session);

        try {
            tx = session.beginTransaction();


            AssetGroup libraryBuilding = juddVenueAssetCreation.buildingBuilder("Guy Hands Library Building", libFloors, libRooms, session);
            AssetGroup cohenBuilding = juddVenueAssetCreation.buildingBuilder("Cohen Building", cohenFloors, cohenRooms, session);
            AssetGroup andrewJuddeBuilding = juddVenueAssetCreation.buildingBuilder("Andrew Judde Building", juddeFloors, juddeBuildingRooms, session);
            AssetGroup atwellBuilding = juddVenueAssetCreation.buildingBuilder("Laurence Atwell Building", atwellFloors, atwellRooms, session);
            AssetGroup lawtonsHouse = juddVenueAssetCreation.buildingBuilder("Lawtons House", lawtonsFloors, lawtonsRooms, session);
            AssetGroup dukeBuilding = juddVenueAssetCreation.buildingBuilder("Neville Duke Building", dukeFloors, dukeRooms, session);
            AssetGroup burtonMusicCentre = juddVenueAssetCreation.buildingBuilder("Sir Humphrey Burton Music Centre", burtonFloors, burtonMusicRooms, session);
            AssetGroup ashtonBuilding = juddVenueAssetCreation.buildingBuilder("Ashton Building", ashtonFloors, ashtonRooms, session);



            theJuddSchool = new AssetGroup(THE_JUDD_SCHOOL, juddVenueAssetCreation.premises, juddVenueAssetCreation.campus, List.of(libraryBuilding, cohenBuilding, andrewJuddeBuilding, atwellBuilding, lawtonsHouse, dukeBuilding, burtonMusicCentre, ashtonBuilding));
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

            List<Asset> classrooms = assets.stream().filter(asset -> asset.getAssetType().equals(juddVenueAssetCreation.classRoom)).toList();

            classrooms.forEach(System.out::println);

            System.out.println("Total number of classrooms: " + classrooms.size());
        }


    }

    @NotNull
    private AssetGroup buildingBuilder(String name, List<String> libFloors, Stream<List<String>> streamOfFloorRoomLists, Session session) {
        List<List<Asset>> listFloorsRooms = streamOfFloorRoomLists.map(strings -> strings.stream().map(this::roomBuilder).toList()).toList();

        listFloorsRooms.forEach(list -> persistEntitySource(session, list));

        List<AssetGroup> listFloors = new ArrayList<>();

        for (int i = 0; i < libFloors.size(); i++) {
            listFloors.add(floorBuilder(libFloors.get(i), listFloorsRooms.get(i)));
        }

        persistEntitySource(session, listFloors);

        AssetGroup completedBuilding = buildingShellBuilder(name, listFloors);
        session.persist(completedBuilding);

        return completedBuilding;
    }

    public JuddVenueAssetCreation(Session session) {

        this.classRoom = PremisesService.getAssetType(session, CoreTypes.CLASS_ROOM_ASSET_TYPE_NAME);
        this.building = PremisesService.getAssetGroupType(session, CoreTypes.BUILDING_ASSET_TYPE_NAME);
        this.premises = PremisesService.getAssetType(session, CoreTypes.PREMISES_ASSET_TYPE_NAME);
        this.campus = PremisesService.getAssetGroupType(session, CoreTypes.CAMPUS_ASSET_GROUP_TYPE_NAME);
        this.floor = PremisesService.getAssetGroupType(session, CoreTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);
    }

    private Asset roomBuilder(String name) {
        return new Asset(name, this.classRoom);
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
