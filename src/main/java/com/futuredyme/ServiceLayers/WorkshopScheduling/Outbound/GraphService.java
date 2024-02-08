package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Asset.AssetClosure;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponentRepository;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.AssetDto;
import com.futuredyme.ServiceLayers.Database.SessionManager;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ClosureDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.GraphDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ProductComponentDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class GraphService {

    private final SessionFactory sessionFactory;
    private final ProductComponentRepository productComponentRepository;

    public GraphService(SessionFactory sessionFactory,
                        ProductComponentRepository productComponentRepository) {
        this.sessionFactory = sessionFactory;
        this.productComponentRepository = productComponentRepository;
    }

    public GraphDto<AssetDto, Long> getAssetGraph(Long nodeId, Integer maxClosureDepth) {
        SessionManager<GraphDto<AssetDto, Long>> objectSessionManager = new SessionManager<>(sessionFactory);
        Predicate<AssetClosure> predicate = (assetClosure) -> assetClosure.getDepth() <= maxClosureDepth;
        Function<Session, GraphDto<AssetDto, Long>> findGraph = (session) -> {
            Asset load = session.byId(Asset.class).load(nodeId);
            Set<Asset> allNodes = load.getAllNodes();
            List<AssetDto> assetDtoList = allNodes.stream().map(AssetDto::extract).distinct().toList();
            Set<AssetClosure> assetClosures = allNodes.stream()
                    .map(Asset::getAllClosures)
                    .flatMap(List::stream)
                    .filter(predicate)
                    .collect(Collectors.toSet());
            Function<AssetClosure, ClosureDto<Long>> extractor = (assetClosure) -> {
                Asset child = assetClosure.getChild();
                Asset parent = assetClosure.getParent();
                Integer depth = assetClosure.getDepth();
                Long id = assetClosure.getId();
                return new ClosureDto<>(
                        child.getId(),
                        parent.getId(),
                        depth,
                        id
                );
            };
            List<ClosureDto<Long>> closureDtoList = assetClosures.stream().map(extractor).toList();
            return new GraphDto<>(assetDtoList, closureDtoList);
        };
        return objectSessionManager.get(findGraph);
    }

    @Transactional
    public GraphDto<ProductComponentDto, Long> getProductComponentGraph(Long productId, Integer depthForQuery) {
        List<ProductComponent> productComponentsByProductId = productComponentRepository.findProductComponentsByProductId(productId);
        List<ProductComponentDto> productComponentDtoList = productComponentsByProductId.stream().map(ProductComponentDto::extract).toList();
        List<ClosureDto<Long>> closureDtoList = productComponentsByProductId.stream()
                .map(ProductComponent::getAllClosures)
                .flatMap(List::stream)
                .distinct().filter(c -> c.getDepth() <= depthForQuery)
                .map(ClosureDto::extractWithLongId)
                .toList();
        return new GraphDto<ProductComponentDto, Long>(
                productComponentDtoList,
                closureDtoList
        );
    }
}
