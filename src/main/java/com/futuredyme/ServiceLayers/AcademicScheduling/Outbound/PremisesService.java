package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound;

import com.futuredyme.Generic.Data.Resources.Asset;
import com.futuredyme.Generic.MetaData.Types.AssetType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.JuddGenerators.JuddVenueAssetCreation;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.ClassRoomDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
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

        sessionFactory.inTransaction(session -> {
            AssetType classroom = getAssetType(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME);

            AssetType premises = getAssetType(session, AssetTypes.PREMISES_ASSET_TYPE_NAME);


            AssetType building = getAssetType(session, AssetTypes.BUILDING_ASSET_TYPE_NAME);

            AssetType floor = getAssetType(session, AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME);

            Asset schoolPremises = getAsset(session, JuddVenueAssetCreation.THE_JUDD_SCHOOL);

            Map<Long, ClassRoomDTO> idToDTOMap = schoolPremises.getFlattenedAssetSet().stream()
                    .filter(asset -> asset.getAssetType().equals(classroom))
                    .map(asset -> new ClassRoomDTO(asset.getId(), asset.getName()))
                    .collect(Collectors.toMap(
                            ClassRoomDTO::getId,
                            Function.identity()
                    ));

            responseList.addAll(idToDTOMap.values());
            responseList.sort(Comparator.comparing(ClassRoomDTO::getBuilding).thenComparing(ClassRoomDTO::getName));
        });
        return responseList;
    }

    public static Asset getAsset(Session session, String name) {
        return session.createSelectionQuery("from Asset a " +
                "where a.name = :name", Asset.class)
                .setParameter("name", name)
                .uniqueResult();
    }


    public static AssetType getAssetType(Session session, String assetTypeName) {
        return session.createSelectionQuery("from AssetType at " +
                "where at.name = :assetTypeName", AssetType.class)
                .setParameter("assetTypeName", assetTypeName)
                .uniqueResult();
    }
}
