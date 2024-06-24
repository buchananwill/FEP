package com.futuredyme.Dto.Bespoke.Nivo;

import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.BiPartiteGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.GenericBiPartiteNode;

import java.util.List;
import java.util.function.Function;

public record NivoNetwork(List<NivoNode> nodes, List<NivoLink> links) {

    public static <A, B, E> NivoNetwork fromBipartiteGraph(BiPartiteGraph<A, B, E> biPartiteGraph, Function<A, String> aToString, Function<B, String> bToString ) {
        Function<BiPartiteNode<A,B>, String> nodeToId = (BiPartiteNode<A,B> node) -> node.isTypeA() ? aToString.apply(node.getTypeAReference()) : bToString.apply(node.getTypeBReference());

        List<NivoNode> nivoNodeList = biPartiteGraph.vertexSet().stream().map(node -> {
            String id = nodeToId.apply(node);
            String color = node.isTypeA() ? "rgb(232, 193, 160)" : "rgb(97, 205, 187)";
            return new NivoNode(id, 0, 24, color);
        }).toList();
        List<NivoLink> nivoLinkList = biPartiteGraph.edgeSet().stream().map(edge -> {
            String sourceId = nodeToId.apply(biPartiteGraph.getEdgeSource(edge));
            String targetId = nodeToId.apply(biPartiteGraph.getEdgeTarget(edge));
            return new NivoLink(sourceId, targetId, 80);
        }).toList();
        return new NivoNetwork(nivoNodeList, nivoLinkList);
    }

}
