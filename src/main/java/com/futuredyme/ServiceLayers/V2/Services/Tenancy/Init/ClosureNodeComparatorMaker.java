package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureNode;

import java.util.Comparator;
import java.util.function.Supplier;

public class ClosureNodeComparatorMaker<N extends ClosureNode<N,C>, C extends Closure<N,C>> implements Supplier<Comparator<N>> {
    @Override
    public Comparator<N> get() {
        return (temp1, temp2) -> {
            if (temp1.getClosureManager().isNonSelfAncestorOf(temp2)) return -1;
            else if (temp2.getClosureManager().isNonSelfAncestorOf(temp1)) return 1;
            int i =  temp2.getClosuresAsParent().size() - temp1.getClosuresAsParent().size();
            if (i != 0) return i;
            else return Math.toIntExact(temp1.getId() - temp2.getId());
        };
    }
}
