package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Data.Generic.Physical.Asset.*;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.ServiceLayers.Dto.Generic.AssetDto;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Services.Processing.GraphDtoBuilder;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PremisesService {

    private final SessionFactory sessionFactory;
    private final AssetRepository assetRepository;
    private final AssetTypeRepository assetTypeRepository;

    public PremisesService(SessionFactory sessionFactory,
                           AssetRepository assetRepository,
                           AssetTypeRepository assetTypeRepository) {
        this.sessionFactory = sessionFactory;
        this.assetRepository = assetRepository;
        this.assetTypeRepository = assetTypeRepository;
    }



    public GraphDto<AssetDto> getPremises() {

        AssetType premises = assetTypeRepository.findByName(AssetTypes.PREMISES_ASSET_TYPE_NAME);

        List<AssetType> list = premises.getClosuresAsParent().stream().map(AssetTypeClosure::getChild).toList();

        List<Asset> byAssetTypeIn = assetRepository.findByAssetTypeIn(list);

        GraphDtoBuilder<Asset, AssetClosure, AssetDto> ncwGraphDtoBuilder = new GraphDtoBuilder<>();

        return ncwGraphDtoBuilder.getGraphDto(byAssetTypeIn);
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
