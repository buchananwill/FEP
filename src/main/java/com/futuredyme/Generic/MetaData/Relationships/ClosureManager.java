package com.futuredyme.Generic.MetaData.Relationships;

import com.futuredyme.Generic.Data.PhysicalAssets.Asset;
import com.futuredyme.Generic.PhysicalEntities.CircularHierarchyException;

import java.util.ArrayList;
import java.util.List;

public class ClosureManager<T extends ClosureNode<T, C>, C extends Closure<T, C>> {
    private final T child;

    public ClosureManager(T child) {
        this.child = child;
    }
    
    public List<C> getAllClosures() {
        List<C> closures = new ArrayList<>();
        List<C> closuresAsParent = child.getClosuresAsParent();
        for (int i = closuresAsParent.size() -1; i > 0 ; i--) {
            closures.add(closuresAsParent.get(i));
        }
        closures.addAll(child.getClosuresAsChild());
        return closures;
    }

    public void attachToParent(T parent) {
        List<C> closuresAsChild = child.getClosuresAsChild();
        if (closuresAsChild.size() > 1) {
            throw new IllegalStateException(String.format("Asset {%s} already child of {%s}.", this, closuresAsChild.get(0).getParent()));
        }
        List<C> proposedHierarchy = parent.getClosuresAsChild();
        List<C> newClosures = new ArrayList<>();
        
        int depthCounter = 1;
        for (Closure<T, C> tClosure : proposedHierarchy) {
            if (tClosure.getParent().equals(child)) {
                throw new CircularHierarchyException(String.format("Asset {%s} already parent of {%s} in the proposed hierarchy.", this, tClosure.getChild()));
            } else {
                // Cache the closure until we've completed the hierarchy parse.
                newClosures.add(child.attachToClosure(tClosure.getParent(), depthCounter));
            }
            depthCounter++;
        }
        newClosures.forEach(child::addClosure);
        for (Closure<T, C> tClosure : child.getClosuresAsParent()) {
            T childOfChild = tClosure.getChild();
            int childDepthCounter = tClosure.getDepth() +1;
            for (Closure<T, C> closure : proposedHierarchy) {
                // Add the closure inline as we've already checked the ascending hierarchy.
                childOfChild.addClosure(tClosure.getChild().attachToClosure(closure.getParent(), childDepthCounter));
                childDepthCounter++;
            }
        }
    }

    public void addClosure(C closure) {
        T closureParent = closure.getParent();
        T closureChild = closure.getChild();
        if (this.child.equals(closureChild)) {
            this.child.getClosuresAsChild().add(closure);
            closureParent.getClosuresAsParent().add(closure);
        } else if (closureParent.equals(child)) {
            this.child.getClosuresAsParent().add(closure);
            closureChild.getClosuresAsChild().add(closure);

        } else throw new IllegalArgumentException(String.format("Cannot add {%s}: this object {%s} is not a child or parent", closure, this));
    }
}
