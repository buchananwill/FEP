package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.jgrapht.traverse.BreadthFirstIterator;

import java.util.*;
import java.util.stream.Collectors;

public class GenericClassificationGraph<TypeA extends LongIdentifiable, TypeB extends LongIdentifiable, Reference>
        extends SimpleWeightedGraph<ClassificationNode<TypeA, TypeB, Reference>, DefaultWeightedEdge>
        implements ClassificationGraph<TypeA, TypeB, Reference, DefaultWeightedEdge>
{

    public Map<Classification<TypeA, TypeB, Reference>, ClassificationNode<TypeA, TypeB, Reference>> getaToNodeMap() {
        return Collections.unmodifiableMap(aToNodeMap);
    }

    public Map<Classification<TypeB, TypeA, Reference>, ClassificationNode<TypeA, TypeB, Reference>> getbToNodeMap() {
        return Collections.unmodifiableMap(bToNodeMap);
    }

    private final Map<Classification<TypeA, TypeB, Reference>, ClassificationNode<TypeA, TypeB, Reference>> aToNodeMap = new HashMap<>();
    private final Map<Classification<TypeB,TypeA, Reference>, ClassificationNode<TypeA, TypeB, Reference>> bToNodeMap = new HashMap<>();

    @Override
    public Set<Classification<TypeA, TypeB, Reference>> getAllTypeAReferences() {
            return this.vertexSet().stream().filter(BiPartiteNode::isTypeA).map(BiPartiteNode::getTypeAReference).collect(Collectors.toSet());
    }


    private final Map<TypeA, Classification<TypeA, TypeB, Reference>> wttToClassificationMap = new HashMap<>();
    private final Map<TypeB, Classification<TypeB, TypeA, Reference>> TypeBToClassificationMap = new HashMap<>();
    private final BiMap<
            Map<TypeA, Integer>, // TaskRequest dependent bandwidth map
            LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>, // Connected Component Layer Map
            LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, List<Integer>> // Output: concurrencyDeltaAndLimitMap.
            > concurrencyDeltaAndLimitQueryCache = new HashBiMap<>();
    private final Map<Classification<TypeA, TypeB, Reference>, LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>> connectedComponentLayerMap = new HashMap<>();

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
            Classification<TypeB, TypeA, Reference> typeBReference = node.getTypeBReference();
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
    public Classification<TypeA, TypeB, Reference> getClassificationA(TypeA TypeA) {
        return wttToClassificationMap.get(TypeA);
    }
    @Override
    public Classification<TypeB, TypeA, Reference> getClassificationB(TypeB TypeB) {
        return TypeBToClassificationMap.get(TypeB);
    }

    public int getClassificationBandwidth(TypeA TypeA) {
        return getClassificationA(TypeA).getBandwidthOfU();
    }

    public LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> getBreadthFirstConnectedComponent(TypeA TypeA) {
        Classification<TypeA, TypeB, Reference> classification = getClassificationA(TypeA);
        if (classification == null) return new LinkedHashMap<>();
        return getBreadthFirstConnectedComponent(classification);
    }

    @Override
    public LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>
    getBreadthFirstConnectedComponent(Classification<TypeA, TypeB, Reference> classification) {
        ClassificationNode<TypeA, TypeB, Reference> node = getaToNodeMap().get(classification);
        if (node == null) return new LinkedHashMap<>();
        return connectedComponentLayerMap.computeIfAbsent(classification, k -> computeConnectedComponentLayersWithRootAs(node));
    }


    protected LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> computeConnectedComponentLayersWithRootAs(ClassificationNode<TypeA, TypeB, Reference> node) {
        boolean currentType = node.isTypeA();
        int currentDepth = 0;
        Set<Classification<TypeA, TypeB, Reference>> leftSet = new HashSet<>();
        Set<Classification<TypeB, TypeA, Reference>> rightSet = new HashSet<>();
        if (!currentType) throw new IllegalArgumentException("Must start at WorkTaskType classification node.");
        BreadthFirstIterator<ClassificationNode<TypeA, TypeB, Reference>, DefaultWeightedEdge> iterator = new BreadthFirstIterator<>(this, node);
        LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> responseMap = new LinkedHashMap<>();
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
    public LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, List<Integer>> computeConcurrencyDeltaAndLimitMap(TypeA TypeAThisRequest, Map<TypeA, Integer> TypeABandwidthMap) {
        LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> breadthFirstConnectedComponent = getBreadthFirstConnectedComponent(TypeAThisRequest);
        if (concurrencyDeltaAndLimitQueryCache.containsKey(TypeABandwidthMap, breadthFirstConnectedComponent)) {
            return concurrencyDeltaAndLimitQueryCache.get(TypeABandwidthMap, breadthFirstConnectedComponent);
        }

        LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, List<Integer>> concurrencyDeltaAndLimitMap = new LinkedHashMap<>();

        int currentDelta = 0;
        int currentLimit = 0;
        Set<TypeB> allTypeBInstances = new HashSet<>();
        for (Map.Entry<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> setSetEntry : breadthFirstConnectedComponent.entrySet()) {

            // Put the set into a list and sort according to their available bandwidth.
            List<Classification<TypeA, TypeB, Reference>> keyAsList = new ArrayList<>(setSetEntry.getKey());
            Comparator<Classification<TypeA, TypeB, Reference>> typeAComparator = getTypeAComparatorOnTypeBBandwidth();
            keyAsList.sort(typeAComparator);

            // Type B set is fine.
            Set<Classification<TypeB, TypeA, Reference>> value = setSetEntry.getValue();


            for (Classification<TypeA, TypeB, Reference> classification : keyAsList) {
                Set<TypeA> setOfT = classification.getSetOfT();
                Set<TypeB> setOfU = classification.getSetOfU();
                for (TypeA TypeA : setOfT) {
                    Integer orDefault = TypeABandwidthMap.getOrDefault(TypeA, 0);
                    currentDelta += orDefault;
                }

                // For each classification in this layer, add the new TypeB bandwidth, checking against the TypeB items add throughout the traversal.
                for (Classification<TypeB, TypeA, Reference> typeBClassification : value) {
                    Set<TypeB> setOfTypeB = typeBClassification.getSetOfT();
                    if (allTypeBInstances.containsAll(setOfTypeB)) continue;
                    if (!setOfU.containsAll(setOfTypeB)) continue;
                    currentLimit += setOfT.size();
                    allTypeBInstances.addAll(setOfTypeB);
                }

                // Add one classification at a time.
                concurrencyDeltaAndLimitMap.put(Set.of(classification), List.of(currentDelta, currentLimit));
            }

        }

        concurrencyDeltaAndLimitQueryCache.put(TypeABandwidthMap, breadthFirstConnectedComponent, concurrencyDeltaAndLimitMap);

        return concurrencyDeltaAndLimitMap;
    }

    private Comparator<Classification<TypeA, TypeB, Reference>> getTypeAComparatorOnTypeBBandwidth() {
        return Comparator.comparing(typeAClass -> typeAClass.getSetOfU().size());
    }
}
