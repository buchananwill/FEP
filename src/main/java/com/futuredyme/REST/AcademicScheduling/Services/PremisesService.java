package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.REST.AcademicScheduling.DTO.ClassRoomDTO;
import com.futuredyme.Sandbox.CoreTypes;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Sandbox.JuddVenueAssetCreation;
import org.hibernate.Session;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PremisesService {
    public static List<ClassRoomDTO> getClassRooms() {
        List<ClassRoomDTO> responseList = new ArrayList<>();

        HibernateDatabaseAccess.getUpdateSessionFactory().inTransaction(session -> {
            AssetType classroom = getAssetType(session, CoreTypes.CLASS_ROOM_ASSET_TYPE_NAME);

            AssetType premises = getAssetType(session, CoreTypes.PREMISES_ASSET_TYPE_NAME);


            AssetGroupType building = getAssetGroupType(session, CoreTypes.BUILDING_ASSET_TYPE_NAME);

            AssetGroupType floor = getAssetGroupType(session, CoreTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);

            AssetGroup schoolPremises = getAssetGroup(session, JuddVenueAssetCreation.THE_JUDD_SCHOOL);

            Map<String, ClassRoomDTO> idToDTOMap = schoolPremises.getFlattenedAssetSet().stream()
                    .filter(asset -> asset.getAssetType().equals(classroom))
                    .map(asset -> new ClassRoomDTO(asset.getAssetId(), asset.getName()))
                    .collect(Collectors.toMap(
                            ClassRoomDTO::getAssetUUID,
                            Function.identity()
                    ));
            schoolPremises.getFlattenedAssetSet().stream()
                    .filter(asset -> asset.getAssetType().equals(premises))
                    .forEach(asset -> {
                        if (asset instanceof AssetGroup assetGroup) {
                            AssetGroupType groupType = assetGroup.getAssetGroupType();
                            if (groupType.equals(building)) {
                                assetGroup.getFlattenedAssetSet().stream().filter(asset1 -> asset1.getAssetType().equals(classroom))
                                        .forEach(asset1 -> idToDTOMap.get(asset1.getAssetId().toString()).setBuilding(assetGroup.getName()));
                            }
                            if (groupType.equals(floor)) {
                                assetGroup.getFlattenedAssetSet().stream().filter(asset1 -> asset1.getAssetType().equals(classroom))
                                        .forEach(asset1 -> idToDTOMap.get(asset1.getAssetId().toString()).setFloor(assetGroup.getName()));
                            }
                        }
                    });
            responseList.addAll(idToDTOMap.values());
            responseList.sort(Comparator.comparing(ClassRoomDTO::getBuilding).thenComparing(ClassRoomDTO::getName));
            session.close();
        });
        return responseList;
    }

    public static AssetGroup getAssetGroup(Session session, String assetGroupName) {
        AssetGroup schoolPremises = session.createSelectionQuery("from AssetGroup ag " +
                        "where ag.assetGroupType.name = :name", AssetGroup.class)
                .setParameter("name", CoreTypes.CAMPUS_ASSET_GROUP_TYPE_NAME)
                .uniqueResult();
        return schoolPremises;
    }

    public static AssetGroupType getAssetGroupType(Session session, String assetGroupTypeName) {
        AssetGroupType building = session.createSelectionQuery("from AssetGroupType agt " +
                "where agt.name = :building", AssetGroupType.class)
                .setParameter("building", CoreTypes.BUILDING_ASSET_TYPE_NAME)
                .uniqueResult();
        return building;
    }

    public static AssetType getAssetType(Session session, String assetTypeName) {
        return session.createSelectionQuery("from AssetType at " +
                "where at.name = :classroom", AssetType.class)
                .setParameter("classroom", assetTypeName)
                .uniqueResult();
    }
}
