package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Transformers;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ClosureDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ClosureNodeDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.DataNode;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.GraphDto;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GraphDtoBuilder<N extends ClosureNode<N, C>, C extends Closure<N, C>> {
    public GraphDto<ClosureNodeDto<N>> getGraphDto(ClosureNode<N, C> rootNode, Function<N,ClosureNodeDto<N>> dtoMapper) {
        Set<N> allNodes = rootNode.getAllNodes();
        Set<C> allClosures = allNodes.stream().map(ClosureNode::getAllClosures).flatMap(List::stream).collect(Collectors.toSet());
        List<ClosureDto> closureDtoList = allClosures.stream().map(ClosureDto::extractWithLongId).toList();
        List<ClosureNodeDto<N>> closureNodeDtoList = allNodes.stream().map(dtoMapper).toList();
        Map<Long, Integer> depthFromRootMap = getDepthFromRootMap(allClosures);
        Map<Long, Integer> numberOfChildrenMap = getNumberOfChildrenMap(allClosures);
        Function<ClosureNodeDto<N>, DataNode<ClosureNodeDto<N>>> nodeMappingFunction = DataNode.getNodeMappingFunction(depthFromRootMap);
        List<DataNode<ClosureNodeDto<N>>> dataNodeList = closureNodeDtoList.stream().map(nodeMappingFunction).sorted((n1, n2) -> {
            int childrenComparison = numberOfChildrenMap.get(n2.id()) - numberOfChildrenMap.get(n1.id());
            return childrenComparison != 0 ? childrenComparison : (int) (n1.id() - n2.id());
        }).toList();
        return new GraphDto<>(dataNodeList, closureDtoList);
    }

    private Map<Long, Integer> getNumberOfChildrenMap(Set<C> allClosures) {
        Map<Long, Integer> numberOfChildrenMap = new HashMap<>();
        allClosures.forEach(closure -> {
            N parent = closure.getParent();
            numberOfChildrenMap.compute(parent.getId(), (k, v) -> v == null ? 1 : v+1 );
                }
        );
        return numberOfChildrenMap;
    }

    @NotNull
    private Map<Long, Integer> getDepthFromRootMap(Set<C> allClosures) {
        Map<Long, Integer> depthFromRootMap = new HashMap<>();
        allClosures.forEach(closure -> {
                    Integer depth = closure.getDepth();
                    N child = closure.getChild();
                    depthFromRootMap.compute(child.getId(), (k, v) -> v == null || depth > v ? depth : v );
                }
        );
        return depthFromRootMap;
    }
}
