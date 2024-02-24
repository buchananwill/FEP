package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Asset.AssetClosure;
import com.futuredyme.Data.Generic.Physical.Asset.AssetType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.ClassRoomDTO;
import com.futuredyme.Sandbox.JuddGenerators.JuddVenueAssetCreation;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PremisesService {

    private final SessionFactory sessionFactory;

    public PremisesService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ClassRoomDTO> getClassRooms() {
        List<ClassRoomDTO> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            AssetType classroom = getAssetType(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME);

            AssetType premises = getAssetType(session, AssetTypes.PREMISES_ASSET_TYPE_NAME);


            AssetType building = getAssetType(session, AssetTypes.BUILDING_ASSET_TYPE_NAME);

            AssetType floor = getAssetType(session, AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);

            Asset schoolPremises = getAsset(session, JuddVenueAssetCreation.THE_JUDD_SCHOOL);

            Map<String, ClassRoomDTO> idToDTOMap = schoolPremises.getAllNodes().stream()
                    .filter(asset -> asset.getAssetType().equals(classroom))
                    .map(asset -> new ClassRoomDTO(asset.getId(), asset.getName()))
                    .collect(Collectors.toMap(
                            ClassRoomDTO::getUuid,
                            Function.identity()
                    ));
            schoolPremises.getAllNodes().stream()
                    .filter(asset -> asset.getAssetType().equals(premises))
                    .forEach(asset -> {

                            AssetType groupType = asset.getAssetType();
                            if (groupType.equals(building)) {
                                asset.getClosuresAsParent().stream().map(AssetClosure::getChild).filter(asset1 -> asset1.getAssetType().equals(classroom))
                                        .forEach(asset1 -> idToDTOMap.get(asset1.getId().toString()).setBuilding(asset.getName()));
                            }
                            if (groupType.equals(floor)) {
                                asset.getClosuresAsParent().stream().map(AssetClosure::getChild).filter(asset1 -> asset1.getAssetType().equals(classroom))
                                        .forEach(asset1 -> idToDTOMap.get(asset1.getId().toString()).setFloor(asset.getName()));
                            }

                    });
            responseList.addAll(idToDTOMap.values());
            responseList.sort(Comparator.comparing(ClassRoomDTO::getBuilding).thenComparing(ClassRoomDTO::getName));
            transaction.commit();
        };
        return responseList;
    }

    public static Asset getAsset(Session session, String assetName) {
        return session.createSelectionQuery("from Asset ag " +
                        "where ag.name = :name", Asset.class)
                .setParameter("name", assetName)
                .uniqueResult();
    }



    public static AssetType getAssetType(Session session, String assetTypeName) {
        return session.createSelectionQuery("from AssetType at " +
                "where at.name = :assetTypeName", AssetType.class)
                .setParameter("assetTypeName", assetTypeName)
                .uniqueResult();
    }
}
