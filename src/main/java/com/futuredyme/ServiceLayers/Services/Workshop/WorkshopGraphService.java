package com.futuredyme.ServiceLayers.Services.Workshop;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Asset.AssetClosure;
import com.futuredyme.Data.Generic.Physical.AttachmentProperties;
import com.futuredyme.Data.Generic.Physical.Product.Component.*;
import com.futuredyme.ServiceLayers.Dto.Generic.AssetDto;
import com.futuredyme.ServiceLayers.Dto.Generic.ClosureDto;
import com.futuredyme.ServiceLayers.Dto.Generic.DataNode;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Workshop.*;
import com.futuredyme.ServiceLayers.Database.SessionManager;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@Profile("update-workshop")
public class WorkshopGraphService {

    private final SessionFactory sessionFactory;
    private final ProductComponentRepository productComponentRepository;
    private final ProductComponentStateRepository productComponentStateRepository;

    public WorkshopGraphService(SessionFactory sessionFactory,
                                ProductComponentRepository productComponentRepository,
                                ProductComponentStateRepository productComponentStateRepository) {
        this.sessionFactory = sessionFactory;
        this.productComponentRepository = productComponentRepository;
        this.productComponentStateRepository = productComponentStateRepository;
    }

    public GraphDto<AssetDto> getAssetGraph(Long nodeId, Integer maxClosureDepth) {
        SessionManager<GraphDto<AssetDto>> objectSessionManager = new SessionManager<>(sessionFactory);
        Predicate<AssetClosure> predicate = (assetClosure) -> assetClosure.getDepth() <= maxClosureDepth;
        Function<Session, GraphDto<AssetDto>> findGraph = (session) -> {
            Asset load = session.byId(Asset.class).load(nodeId);
            Set<Asset> allNodes = load.getAllNodes();
            Set<AssetClosure> assetClosures = allNodes.stream()
                    .map(Asset::getAllClosures)
                    .flatMap(List::stream)
                    .filter(predicate)
                    .collect(Collectors.toSet());
            Map<Long, Integer> furthestDistanceFromRootMap = new HashMap<>();
            Function<AssetClosure, ClosureDto> extractor = (assetClosure) -> {
                Long childId = assetClosure.getChild().getId();

                Asset parent = assetClosure.getParent();
                Integer depth = assetClosure.getDepth();
                furthestDistanceFromRootMap.compute(childId, (k, oldDepth) -> oldDepth == null || oldDepth < depth ? depth : oldDepth);
                Long id = assetClosure.getId();
                return new ClosureDto(
                        id,
                        assetClosure.getClass().getTypeName(),
                        parent.getId(),
                        childId,
                        depth,
                        assetClosure.getWeighting()
                );
            };
            Function<AssetDto, DataNode<AssetDto>> assetNodeExtractor = (asset) -> {
                return new DataNode<>(asset, asset.id(), furthestDistanceFromRootMap.get(asset.id()));
            };
            List<DataNode<AssetDto>> dataNodeList = allNodes.stream().map(AssetDto::extract).distinct().map(assetNodeExtractor).toList();
            List<ClosureDto> closureDtoList = assetClosures.stream().map(extractor).toList();


            return new GraphDto<>(dataNodeList, closureDtoList);
        };
        return objectSessionManager.get(findGraph);
    }

    @Transactional
    public GraphDto<ProductComponentDto> getProductComponentGraph(Long productId, Integer depthForQuery) {
        List<ProductComponent> productComponentsByProductId = productComponentRepository.findProductComponentsByProductId(productId);
        List<ProductComponentDto> productComponentDtoList = productComponentsByProductId.stream().map(ProductComponentDto::extract).toList();
        List<ProductComponentAttachment> closureList = productComponentsByProductId.stream()
                .map(ProductComponent::getAllClosures)
                .flatMap(List::stream)
                .distinct().filter(c -> c.getDepth() <= depthForQuery).toList();
        Map<Long, Integer> maxDepthMap = new HashMap<>();
        List<ClosureDto> closureDtoList = new ArrayList<>();
        for (ProductComponentAttachment productComponentClosure : closureList) {
            Long id = productComponentClosure.getChild().getId();
            Integer depth = productComponentClosure.getDepth();
            maxDepthMap.compute(id, (k, oldValue) -> oldValue == null || oldValue < depth ? depth : oldValue);
            closureDtoList.add(ClosureDto.extractWithLongId(productComponentClosure));
        }
        Function<ProductComponentDto, DataNode<ProductComponentDto>> nodeMappingFunction = DataNode.getNodeMappingFunction(maxDepthMap);
        List<DataNode<ProductComponentDto>> productComponentDtoNodeList = productComponentDtoList.stream().map(nodeMappingFunction).toList();
        return new GraphDto<>(
                productComponentDtoNodeList,
                closureDtoList
        );
    }

    @Transactional
    public GraphDto<ProductComponentStateDto> getProductComponentStateGraph(Long productId, Integer depthForQuery) {
        List<ProductComponentState> productComponentStatesByProductId = productComponentStateRepository.findProductComponentStatesByProductId(productId);
        List<ProductComponentStateDto> productComponentStateDtoList = productComponentStatesByProductId.stream().map(ProductComponentStateDto::extract).toList();
        List<ProductComponentStateDependency> closureList = productComponentStatesByProductId.stream()
                .map(ProductComponentState::getAllClosures)
                .flatMap(List::stream)
                .distinct().filter(c -> c.getDepth() <= depthForQuery).toList();
        Map<Long, Integer> totalPrerequisiteTasks = new HashMap<>();
        List<ClosureDto> closureDtoList = new ArrayList<>();
        for (ProductComponentStateDependency productComponentStateDependency : closureList) {
            Long id = productComponentStateDependency.getChild().getId();
            int totalTimeToAttach = productComponentStateDependency
                    .getChild()
                    .getClosuresAsChild()
                    .stream().filter(c -> c.getDepth() >= 1)
                    .map(ProductComponentStateDependency::getParent)
                    .map(ProductComponentState::getEntity)
                    .map(ProductComponent::getClosuresAsChild)
                    .flatMap(List::stream)
                    .filter(c -> c.getDepth() == 1)
                    .distinct()
                    .map(ProductComponentAttachment::getAttachmentProperties)
                    .mapToInt(AttachmentProperties::getTimeToAttachMs)
                    .reduce(0, Integer::sum);
            totalPrerequisiteTasks.compute(id, (k, oldValue) -> oldValue == null ? totalTimeToAttach : oldValue);
            closureDtoList.add(ClosureDto.extractWithLongId(productComponentStateDependency));
        }
        Function<ProductComponentStateDto, DataNode<ProductComponentStateDto>> nodeMappingFunction = DataNode.getNodeMappingFunction(totalPrerequisiteTasks);
        List<DataNode<ProductComponentStateDto>> productComponentDtoNodeList = productComponentStateDtoList
                .stream()
                .map(nodeMappingFunction)
                .sorted((dn1, dn2) -> (dn2.distanceFromRoot() - dn1.distanceFromRoot())*-1)
                .toList();
        return new GraphDto<>(
                productComponentDtoNodeList,
                closureDtoList
        );
    }

}
