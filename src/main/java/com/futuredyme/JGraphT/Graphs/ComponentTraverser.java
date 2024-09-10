package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.Cache.LinkedHashMapClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.BiFunction;

public class ComponentTraverser<TypeA extends LongIdentifiable, TypeB extends LongIdentifiable, Reference> {

    private static final Logger log = LoggerFactory.getLogger(ComponentTraverser.class);
    private final BiMap<
            Map<TypeA, Integer>, // TaskRequest dependent bandwidth map
            LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>, // Connected Component Layer Map
            ClassificationComponentTraversalMap<TypeA, TypeB, Reference> // Output: concurrencyDeltaAndLimitMap.
            > concurrencyDeltaAndLimitQueryCache = new HashBiMap<>();

    private final BiFunction<TypeA, Comparator<Classification<TypeA, TypeB, Reference>>, LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>> componentGetter;

    public ComponentTraverser(BiFunction<TypeA, Comparator<Classification<TypeA, TypeB, Reference>>, LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>> componentGetter) {
        this.componentGetter = componentGetter;
    }

    /**
     * This is a drastic oversimplification:
     * 1. We cannot assume that there is a 1:1 correspondence between the numerical bandwidth of TypeA, and the number of TypeB this requires.
     * 2. {@link ResourceRequirementItem} explicitly allows differing values of "numberRequired".
     * 3. The Set<TypeA> of a Classification only requires that the TypeA items are draw on an identical pool of TypeB.
     * 4. Each TypeA could have a separate numberRequired for both the RRIs that it has, and with respect to other TypeA's in the Classification.
     * 5. <strong>We cannot usefully compute an absolute limit of TypeA, because it depends on the exact distribution of TypeA's and TypeB's</strong>.
     * 6. Instead of a TypeB numerical erasure, we need to accumulate references to each TypeB set.
     * A proper resolution of this calculation requires:
     * 1. A maps accumulating actual references to TypeA and TypeB sets.
     * 2. A function to ascertain whether given the sets of TypeA, the accumulated sets of TypeB can support this bandwidth.
     *
     * @param TypeABandwidthMap is a map holding the number of each TypeA that is proposed for this concurrency check.
     * */

    public ClassificationComponentTraversalMap<TypeA, TypeB, Reference> computeConcurrencyDeltaAndLimitMap(TypeA TypeAThisRequest, Map<TypeA, Integer> TypeABandwidthMap, Comparator<Classification<TypeA, TypeB, Reference>> comparator) {
        LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> breadthFirstConnectedComponent = componentGetter.apply(TypeAThisRequest, comparator);
        if (concurrencyDeltaAndLimitQueryCache.containsKey(TypeABandwidthMap, breadthFirstConnectedComponent)) {
            return concurrencyDeltaAndLimitQueryCache.get(TypeABandwidthMap, breadthFirstConnectedComponent);
        }

        ClassificationComponentTraversalMap<TypeA, TypeB, Reference> concurrencyDeltaAndLimitMap = new LinkedHashMapClassificationComponentTraversalMap<>();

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

                // For each classification in this layer, add the new TypeB bandwidth, checking against the TypeB items added throughout the traversal.
                for (Classification<TypeB, TypeA, Reference> typeBClassification : value) {
                    Set<TypeB> setOfTypeB = typeBClassification.getSetOfT();
                    if (allTypeBInstances.containsAll(setOfTypeB)) continue;
                    if (!setOfU.containsAll(setOfTypeB)) continue;
                    currentLimit += setOfTypeB.size();
                    allTypeBInstances.addAll(setOfTypeB);
                }

                // Add one classification at a time.
                concurrencyDeltaAndLimitMap.put(Set.of(classification), List.of(currentDelta, currentLimit));
            }

        }

        concurrencyDeltaAndLimitQueryCache.put(TypeABandwidthMap, breadthFirstConnectedComponent, concurrencyDeltaAndLimitMap);
        log.debug(concurrencyDeltaAndLimitMap.toString());
        return concurrencyDeltaAndLimitMap;
    }

    private Comparator<Classification<TypeA, TypeB, Reference>> getTypeAComparatorOnTypeBBandwidth() {
        return Comparator.comparing(typeAClass -> typeAClass.getSetOfU().size());
    }


}
