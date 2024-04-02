package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.ServiceLayers.Dto.Generic.ClosureDto;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import com.futuredyme.ServiceLayers.Dto.Generic.DataNode;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GraphDtoBuilder<N extends ClosureNode<N, C> & SelfSerializing<N, W, Long>, C extends Closure<N, C>, W extends DtoWrapper<N, W, Long>> {
    public GraphDto<W> getExhaustiveGraphDto(Collection<N> nodes) {
        Set<N> allNodes = new HashSet<>(nodes);
        Set<C> allClosures = allNodes.stream()
                .map(ClosureNode::getClosureManager)
                .map(ClosureManager::getAllClosures)
                .flatMap(List::stream)
                .filter(c -> allNodes.contains(c.getParent()) && allNodes.contains(c.getChild()))
                .collect(Collectors.toSet());
        return getGraphDto(allClosures, allNodes);
    }

    public GraphDto<W> getGraphFromRoot(N rootNode) {
        Set<N> nodes = rootNode.getClosuresAsParent().stream().map(C::getChild).collect(Collectors.toSet());
        Set<C> closures = nodes.stream().map(N::getClosuresAsParent).flatMap(List::stream).collect(Collectors.toSet());
        return getGraphDto(closures, nodes);
    }

    @NotNull
    private GraphDto<W> getGraphDto(Set<C> allClosures, Set<N> allNodes) {
        List<ClosureDto> closureDtoList = allClosures.stream().map(ClosureDto::extractWithLongId).toList();
        List<W> nodeDtoWrapperList = allNodes.stream().map(N::convertToDto).toList();
        Map<Long, Integer> depthFromRootMap = getDepthFromRootMap(allClosures);
        Map<Long, Integer> numberOfChildrenMap = getNumberOfChildrenMap(allClosures);

        Function<W, DataNode<W>> nodeMappingFunction = getNodeMappingFunction(depthFromRootMap);
        List<DataNode<W>> dataNodeList = nodeDtoWrapperList.stream().map(nodeMappingFunction).sorted((n1, n2) -> {
            int childrenComparison = numberOfChildrenMap.get(n2.id()) - numberOfChildrenMap.get(n1.id());
            return childrenComparison != 0 ? childrenComparison : (int) (n1.id() - n2.id());
        }).toList();
        return new GraphDto<>(dataNodeList, closureDtoList);
    }

    private Function<W, DataNode<W>> getNodeMappingFunction(Map<Long, Integer> depthFromRootMap) {
        return (W data) -> new DataNode<>(data, data.getId(), depthFromRootMap.get(data.getId()));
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

    public Stream<C> getTypeClosureList(N parent, Integer depth, String depthOp){
        Stream<C> stream = parent.getClosuresAsParent().stream();
        switch (depthOp) {
            case ">" -> {
                return stream.filter(c -> c.getDepth() > depth);
            }
            case ">=" -> {
                return stream.filter(c -> c.getDepth() >= depth);
            }
            case "<" -> {
                return stream.filter(c -> c.getDepth() < depth);
            }
            case "<=" -> {
                return stream.filter(c -> c.getDepth() <= depth);
            }
            case "=" -> {
                return stream.filter(c -> c.getDepth().equals(depth));
            }
            case "!=" -> {
                return stream.filter(c -> !c.getDepth().equals(depth));
            }
            default -> throw new IllegalArgumentException("Unsupported depth operation: " + depthOp);
        }
    }


}
