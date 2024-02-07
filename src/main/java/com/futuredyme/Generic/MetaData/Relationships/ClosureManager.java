package com.futuredyme.Generic.MetaData.Relationships;

import com.futuredyme.Generic.PhysicalEntities.CircularHierarchyException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    /**
     * Finds all the Closure relating to parents above this child and returns them.
     * Removal must be handled by persistence layer.
     * */
    public List<C> detachFromParent() {
        List<C> closuresAsChild = child.getClosuresAsChild();
        closuresAsChild.sort(Comparator.comparingInt(Closure::getDepth));
        List<C> childNotToSelf = closuresAsChild.stream().filter(c -> !c.getParent().equals(child)).toList();
        Set<T> erstwhileParents = childNotToSelf.stream().map(Closure::getParent).collect(Collectors.toSet());
        List<C> listOfDetachedClosures = child.getClosuresAsParent().stream().map(closure -> closure.getChild().getClosuresAsChild()).flatMap(List::stream).filter(closure -> erstwhileParents.contains(closure.getParent())).collect(Collectors.toCollection(ArrayList::new));
        if (!childNotToSelf.isEmpty()) {
            listOfDetachedClosures.addAll(childNotToSelf);
        }
        return listOfDetachedClosures;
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
