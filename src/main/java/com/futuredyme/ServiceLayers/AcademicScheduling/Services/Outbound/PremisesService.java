package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetGroup;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.ClassRoomDTO;
import com.futuredyme.Sandbox.JuddVenueAssetCreation;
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


            AssetGroupType building = getAssetGroupType(session, AssetTypes.BUILDING_ASSET_TYPE_NAME);

            AssetGroupType floor = getAssetGroupType(session, AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);

            AssetGroup schoolPremises = getAssetGroup(session, JuddVenueAssetCreation.THE_JUDD_SCHOOL);

            Map<String, ClassRoomDTO> idToDTOMap = schoolPremises.getFlattenedAssetSet().stream()
                    .filter(asset -> asset.getAssetType().equals(classroom))
                    .map(asset -> new ClassRoomDTO(asset.getId(), asset.getName()))
                    .collect(Collectors.toMap(
                            ClassRoomDTO::getUuid,
                            Function.identity()
                    ));
            schoolPremises.getFlattenedAssetSet().stream()
                    .filter(asset -> asset.getAssetType().equals(premises))
                    .forEach(asset -> {
                        if (asset instanceof AssetGroup assetGroup) {
                            AssetGroupType groupType = assetGroup.getAssetGroupType();
                            if (groupType.equals(building)) {
                                assetGroup.getFlattenedAssetSet().stream().filter(asset1 -> asset1.getAssetType().equals(classroom))
                                        .forEach(asset1 -> idToDTOMap.get(asset1.getId().toString()).setBuilding(assetGroup.getName()));
                            }
                            if (groupType.equals(floor)) {
                                assetGroup.getFlattenedAssetSet().stream().filter(asset1 -> asset1.getAssetType().equals(classroom))
                                        .forEach(asset1 -> idToDTOMap.get(asset1.getId().toString()).setFloor(assetGroup.getName()));
                            }
                        }
                    });
            responseList.addAll(idToDTOMap.values());
            responseList.sort(Comparator.comparing(ClassRoomDTO::getBuilding).thenComparing(ClassRoomDTO::getName));
            transaction.commit();
        };
        return responseList;
    }

    public static AssetGroup getAssetGroup(Session session, String assetGroupName) {
        AssetGroup assetGroup = session.createSelectionQuery("from AssetGroup ag " +
                        "where ag.name = :name", AssetGroup.class)
                .setParameter("name", assetGroupName)
                .uniqueResult();
        return assetGroup;
    }

    public static AssetGroupType getAssetGroupType(Session session, String assetGroupTypeName) {
        AssetGroupType assetGroupType = session.createSelectionQuery("from AssetGroupType agt " +
                "where agt.name = :assetGroupType", AssetGroupType.class)
                .setParameter("assetGroupType", assetGroupTypeName)
                .uniqueResult();
        return assetGroupType;
    }

    public static AssetType getAssetType(Session session, String assetTypeName) {
        return session.createSelectionQuery("from AssetType at " +
                "where at.name = :assetTypeName", AssetType.class)
                .setParameter("assetTypeName", assetTypeName)
                .uniqueResult();
    }
}
