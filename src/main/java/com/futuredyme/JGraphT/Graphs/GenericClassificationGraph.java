package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.jgrapht.traverse.BreadthFirstIterator;

import java.util.*;
import java.util.stream.Collectors;

public class GenericClassificationGraph<TypeA extends LongIdentifiable, TypeB extends LongIdentifiable, Reference>
        extends SimpleWeightedGraph<ClassificationNode<TypeA, TypeB, Reference>, DefaultWeightedEdge>
        implements BandwidthClassificationGraph<TypeA, TypeB, Reference, DefaultWeightedEdge>
{

    public Map<BandwidthClassification<TypeA, TypeB, Reference>, ClassificationNode<TypeA, TypeB, Reference>> getaToNodeMap() {
        return Collections.unmodifiableMap(aToNodeMap);
    }

    public Map<BandwidthClassification<TypeB, TypeA, Reference>, ClassificationNode<TypeA, TypeB, Reference>> getbToNodeMap() {
        return Collections.unmodifiableMap(bToNodeMap);
    }

    private final Map<BandwidthClassification<TypeA, TypeB, Reference>, ClassificationNode<TypeA, TypeB, Reference>> aToNodeMap = new HashMap<>();
    private final Map<BandwidthClassification<TypeB,TypeA, Reference>, ClassificationNode<TypeA, TypeB, Reference>> bToNodeMap = new HashMap<>();

    @Override
    public Set<BandwidthClassification<TypeA, TypeB, Reference>> getAllTypeAReferences() {
            return this.vertexSet().stream().filter(BiPartiteNode::isTypeA).map(BiPartiteNode::getTypeAReference).collect(Collectors.toSet());
    }


    private final Map<TypeA, BandwidthClassification<TypeA, TypeB, Reference>> wttToClassificationMap = new HashMap<>();
    private final Map<TypeB, BandwidthClassification<TypeB, TypeA, Reference>> TypeBToClassificationMap = new HashMap<>();
    private final BiMap<
            Map<TypeA, Integer>, // TaskRequest dependent bandwidth map
            LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>>, // Connected Component Layer Map
            LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, List<Integer>> // Output: concurrencyDeltaAndLimitMap.
            > concurrencyDeltaAndLimitQueryCache = new HashBiMap<>();
    private final Map<BandwidthClassification<TypeA, TypeB, Reference>, LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>>> connectedComponentLayerMap = new HashMap<>();

    public GenericClassificationGraph(Class<? extends DefaultWeightedEdge> edgeClass) {
        super(edgeClass);
    }

    public GenericClassificationGraph() {
        super(DefaultWeightedEdge.class);
    }

    @Override
    public ClassificationNode<TypeA, TypeB, Reference> addVertex() {
        throw new UnsupportedOperationException("Nodes must be supplier with a reference to A or B");
    }

    @Override
    public boolean addVertex(ClassificationNode<TypeA, TypeB, Reference> node) {
        if (node.isTypeA()) {
            node.getTypeAReference().getSetOfT().forEach(wtt -> wttToClassificationMap.put(wtt, node.getTypeAReference()));
            aToNodeMap.put(node.getTypeAReference(), node);
        } else {
            BandwidthClassification<TypeB, TypeA, Reference> typeBReference = node.getTypeBReference();
            typeBReference.getSetOfT().forEach(TypeB -> TypeBToClassificationMap.put(TypeB, typeBReference));
            bToNodeMap.put(typeBReference, node);
        }
        return super.addVertex(node);
    }

    @Override
    public DefaultWeightedEdge addEdge(ClassificationNode<TypeA, TypeB, Reference> sourceVertex, ClassificationNode<TypeA, TypeB, Reference> targetVertex) {
        if (!sourceVertex.isTypeA() || targetVertex.isTypeA()) throw new IllegalArgumentException("Source vertex must be Type A. Target vertex must be Type B");
        return super.addEdge(sourceVertex, targetVertex);
    }

    @Override
    public boolean addEdge(ClassificationNode<TypeA, TypeB, Reference> sourceVertex, ClassificationNode<TypeA, TypeB, Reference> targetVertex, DefaultWeightedEdge e) {
        if (!sourceVertex.isTypeA() || targetVertex.isTypeA()) throw new IllegalArgumentException("Source vertex must be Type A. Target vertex must be Type B");
        return super.addEdge(sourceVertex, targetVertex, e);
    }

    @Override
    public BandwidthClassification<TypeA, TypeB, Reference> getClassificationA(TypeA TypeA) {
        return wttToClassificationMap.get(TypeA);
    }
    @Override
    public BandwidthClassification<TypeB, TypeA, Reference> getClassificationB(TypeB TypeB) {
        return TypeBToClassificationMap.get(TypeB);
    }

    public int getClassificationBandwidth(TypeA TypeA) {
        return getClassificationA(TypeA).getBandwidthOfU();
    }

    public LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> getBreadthFirstConnectedComponent(TypeA TypeA) {
        BandwidthClassification<TypeA, TypeB, Reference> classification = getClassificationA(TypeA);
        if (classification == null) return new LinkedHashMap<>();
        return getBreadthFirstConnectedComponent(classification);
    }

    @Override
    public LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>>
    getBreadthFirstConnectedComponent(BandwidthClassification<TypeA, TypeB, Reference> classification) {
        Map<BandwidthClassification<TypeA, TypeB, Reference>, ClassificationNode<TypeA, TypeB, Reference>> typeABiPartiteNodeMap = getaToNodeMap();
        ClassificationNode<TypeA, TypeB, Reference> node = getaToNodeMap().get(classification);
        if (node == null) return new LinkedHashMap<>();
        return connectedComponentLayerMap.computeIfAbsent(classification, k -> computeConnectedComponentLayersWithRootAs(node));
    }


    protected LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> computeConnectedComponentLayersWithRootAs(ClassificationNode<TypeA, TypeB, Reference> node) {
        boolean currentType = node.isTypeA();
        int currentDepth = 0;
        Set<BandwidthClassification<TypeA, TypeB, Reference>> leftSet = new HashSet<>();
        Set<BandwidthClassification<TypeB, TypeA, Reference>> rightSet = new HashSet<>();
        if (!currentType) throw new IllegalArgumentException("Must start at WorkTaskType classification node.");
        BreadthFirstIterator<ClassificationNode<TypeA, TypeB, Reference>, DefaultWeightedEdge> iterator = new BreadthFirstIterator<>(this, node);
        LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> responseMap = new LinkedHashMap<>();
        boolean continueSearch = true;
        while (iterator.hasNext() && continueSearch) {
            ClassificationNode<TypeA, TypeB, Reference> next = iterator.next();
            int nextDepth = iterator.getDepth(next);
            if (nextDepth != currentDepth && nextDepth % 2 == 0) {
                responseMap.put(leftSet, rightSet);
                continueSearch = !rightSet.isEmpty();
                leftSet = new HashSet<>();
                rightSet = new HashSet<>();
                currentDepth = nextDepth;
            }
            if (nextDepth % 2 == 0) {
                leftSet.add(next.getTypeAReference());
            } else {
                rightSet.add(next.getTypeBReference());
            }
        }
        if (!responseMap.containsKey(leftSet)) responseMap.put(leftSet, rightSet);
        return responseMap;
    }


    @Override
    public LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, List<Integer>> computeConcurrencyDeltaAndLimitMap(TypeA TypeAThisRequest, Map<TypeA, Integer> TypeABandwidthMap) {
        LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> breadthFirstConnectedComponent = getBreadthFirstConnectedComponent(TypeAThisRequest);
        if (concurrencyDeltaAndLimitQueryCache.containsKey(TypeABandwidthMap, breadthFirstConnectedComponent)) {
            return concurrencyDeltaAndLimitQueryCache.get(TypeABandwidthMap, breadthFirstConnectedComponent);
        }

        LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, List<Integer>> concurrencyDeltaAndLimitMap = new LinkedHashMap<>();

        int currentDelta = 0;
        int currentLimit = 0;
        for (Map.Entry<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> setSetEntry : breadthFirstConnectedComponent.entrySet()) {
            Set<BandwidthClassification<TypeA, TypeB, Reference>> key = setSetEntry.getKey();
            Set<BandwidthClassification<TypeB, TypeA, Reference>> value = setSetEntry.getValue();
            for (BandwidthClassification<TypeA, TypeB, Reference> classification : key) {
                Set<TypeA> setOfT = classification.getSetOfT();
                for (TypeA TypeA : setOfT) {
                    Integer orDefault = TypeABandwidthMap.getOrDefault(TypeA, 0);
                    currentDelta += orDefault;
                }
            }
            for (BandwidthClassification<TypeB, TypeA, Reference> providerRoleSuitabilityClassification : value) {
                Set<TypeB> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                currentLimit += setOfT.size();
            }
            concurrencyDeltaAndLimitMap.put(key, List.of(currentDelta, currentLimit));
        }

        concurrencyDeltaAndLimitQueryCache.put(TypeABandwidthMap, breadthFirstConnectedComponent, concurrencyDeltaAndLimitMap);

        return concurrencyDeltaAndLimitMap;
    }
}
