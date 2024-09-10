package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public class ComponentTraverserWithClassificationPredicate<TypeA extends LongIdentifiable, TypeB extends LongIdentifiable, Reference> {

    private static final Logger log = LoggerFactory.getLogger(ComponentTraverserWithClassificationPredicate.class);

    private final BiFunction<TypeA, Comparator<Classification<TypeA, TypeB, Reference>>, LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>> componentGetter;

    public ComponentTraverserWithClassificationPredicate(BiFunction<TypeA, Comparator<Classification<TypeA, TypeB, Reference>>, LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>>> componentGetter) {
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
     *  */

    public LinkedHashMap<Classification<TypeA, TypeB, Reference>, Boolean> computeClassificationTraversalAndInspectionMap(TypeA nodeOfTypeA, Comparator<Classification<TypeA, TypeB, Reference>> comparator, BiPredicate<Set<TypeA>, Set<TypeB>> resourceInspectionPredicate) {
        LinkedHashMap<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> breadthFirstConnectedComponent = componentGetter.apply(nodeOfTypeA, comparator);
        LinkedHashMap<Classification<TypeA, TypeB, Reference>, Boolean> inspectionLayers = new LinkedHashMap<>();

        Set<TypeA> accumulatedTypeAInstances = new HashSet<>();
        Set<TypeB> accumulatedTypeBInstances = new HashSet<>();
        boolean didLayerPass = true;
        for (Map.Entry<Set<Classification<TypeA, TypeB, Reference>>, Set<Classification<TypeB, TypeA, Reference>>> setSetEntry : breadthFirstConnectedComponent.entrySet()) {
            if (!didLayerPass) break;
            // Put the set into a list and sort according to their available bandwidth.
            List<Classification<TypeA, TypeB, Reference>> keyAsList = new ArrayList<>(setSetEntry.getKey());
            Comparator<Classification<TypeA, TypeB, Reference>> typeAComparator = getTypeAComparatorOnTypeBBandwidth();
            keyAsList.sort(typeAComparator);

            for (Classification<TypeA, TypeB, Reference> classification : keyAsList) {
                Set<TypeA> setOfT = classification.getSetOfT();
                Set<TypeB> setOfU = classification.getSetOfU();
                accumulatedTypeAInstances.addAll(setOfT);
                accumulatedTypeBInstances.addAll(setOfU);
                didLayerPass = resourceInspectionPredicate.test(accumulatedTypeAInstances, accumulatedTypeBInstances);
                inspectionLayers.put(classification, didLayerPass);
                if (!didLayerPass) break;

            }

        }

        return inspectionLayers;
    }

    private Comparator<Classification<TypeA, TypeB, Reference>> getTypeAComparatorOnTypeBBandwidth() {
        return Comparator.comparing(typeAClass -> typeAClass.getSetOfU().size());
    }


}
