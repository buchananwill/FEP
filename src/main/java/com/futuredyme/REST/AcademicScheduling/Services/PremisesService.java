package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.AssetType;
import com.futuredyme.REST.AcademicScheduling.DTO.ClassRoomDTO;
import com.futuredyme.Sandbox.JuddVenueAssetCreation;
import com.futuredyme.Data.HibernateSupabaseAccess;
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
        AssetType classroom = JuddVenueAssetCreation.CLASS_ROOM;
        AssetType premises = JuddVenueAssetCreation.PREMISES;
        AssetGroupType building = JuddVenueAssetCreation.BUILDING;
        AssetGroupType floor = JuddVenueAssetCreation.FLOOR;

        HibernateSupabaseAccess.getUpdateSessionFactory().inTransaction(session -> {
            AssetGroup schoolPremises = session.createSelectionQuery("from AssetGroup ag " +
                            "where ag.assetGroupType.name = :name", AssetGroup.class)
                    .setParameter("name", JuddVenueAssetCreation.campus.getName())
                    .uniqueResult();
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
}
