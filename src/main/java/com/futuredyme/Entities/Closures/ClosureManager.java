package com.futuredyme.Entities.Closures;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ClosureManager<N extends ClosureNode<N, C>, C extends Closure<N, C>> implements ClosureManagerInterface<N, C>{
    private final N child;
    private final BiFunction<N, N, C> closureConstructor;
    private boolean shortestPath = true;

    public ClosureManager(N child, BiFunction<N, N, C> parentChildClosureConstructor) {
        this.child = child;
        this.closureConstructor = parentChildClosureConstructor;
    }

    public boolean isShortestPath() {
        return shortestPath;
    }

    public ClosureManager<N, C> setShortestPath(boolean shortestPath) {
        this.shortestPath = shortestPath;
        return this;
    }

    public void addRecursiveRelationship() {
        C c = this.attachToClosure(child, 0);
        addClosure(c);
    }

    private C attachToClosure(N parent, int depth) {
        C c = closureConstructor.apply(parent, child);
        c.setDepth(depth);
        return c;
    }

    /**
     * Returns all the Closures of which this.child is a member as child or parent.
     * */
    public List<C> getAllClosures() {
        List<C> closures = new ArrayList<>();
        List<C> closuresAsParent = child.getClosuresAsParent();
        for (int i = closuresAsParent.size() -1; i >= 0 ; i--) {
            closures.add(closuresAsParent.get(i));
        }
        closures.addAll(child.getClosuresAsChild());
        return closures;
    }

    public void addClosure(C closure) {
        N closureParent = closure.getParent();
        N closureChild = closure.getChild();
        if (this.child.equals(closureChild)) {
            this.child.getClosuresAsChild().add(closure);
            closureParent.getClosuresAsParent().add(closure);
        } else if (closureParent.equals(child)) {
            this.child.getClosuresAsParent().add(closure);
            closureChild.getClosuresAsChild().add(closure);

        } else throw new IllegalArgumentException(String.format("Cannot add {%s}: this object {%s} is not a child or parent", closure, this));
    }

    @Override
    public void attachToParent(N parent) {
        if (child.getClosuresAsChild().stream().anyMatch(c -> c.getDepth()<=1 && c.getParent().equals(parent))) return; // If the parent is already directly attached, do nothing.
        List<C> proposedHierarchy = parent.getClosuresAsChild();
        validateNewClosures(proposedHierarchy);

        List<C> closuresAsParent = child.getClosuresAsParent();
        propagateClosuresToChildren(closuresAsParent, proposedHierarchy);
    }

    protected void validateNewClosures(List<C> proposedHierarchy) {
        Set<C> newClosures = new LinkedHashSet<>();
        Map<N, C> existingClosureMap = child.getClosuresAsChild().stream().collect(Collectors.toMap(
                Closure::getParent,
                Function.identity()
        ));

        for (Closure<N, C> tClosure : proposedHierarchy) {
            if (tClosure.getParent().equals(child) && !tClosure.getDepth().equals(0)) {
                throw new CircularHierarchyException(String.format("Node {%s} already parent of {%s} in the proposed hierarchy.", this.child, tClosure.getChild()));
            } else
//                if (!tClosure.getChild().equals(child))
                {
                // Get the depth
                int depthCounter = tClosure.getDepth() + 1;
                N parent = tClosure.getParent();
                // Check if this parent is already connected
                C closureOrNull = existingClosureMap.get(parent);
                if (closureOrNull != null) {
                    // Either update the shortest path
                    depthCounter = shortestPath ? Math.min(closureOrNull.getDepth(), depthCounter) : Math.max(closureOrNull.getDepth(), depthCounter);
                    closureOrNull.setDepth(depthCounter);
                } else {
                    // Or cache a new closure until the hierarchy is loop-free
                    newClosures.add(this.attachToClosure(parent, depthCounter));
                }
            }

        }
        newClosures.forEach(this::addClosure);
    }

    protected void propagateClosuresToChildren(List<C> closuresAsParent, List<C> proposedHierarchy) {
        for (C tClosure : closuresAsParent) {
            Set<C> newClosures = new LinkedHashSet<>();
            N childOfChild = tClosure.getChild();
            Map<N, C> mapOfExistingClosures = childOfChild.getClosuresAsChild().stream().collect(Collectors.toMap(
                    Closure::getParent,
                    c -> c
            ));
            if (childOfChild.equals(child)) continue;
            int childDepthOffset = tClosure.getDepth() + 1;
            for (C closure : proposedHierarchy) {
                C closureOrNull = mapOfExistingClosures.get(closure.getParent());
                if (closureOrNull != null) {
                    Integer currentDepth = closureOrNull.getDepth();
                    int updatedPath = shortestPath ? Math.min(childDepthOffset, currentDepth) : Math.max(childDepthOffset, currentDepth);
                    closureOrNull.setDepth(updatedPath);
                } else {
                newClosures.add(tClosure.getChild().getClosureManager().attachToClosure(closure.getParent(), childDepthOffset));

                }

            }
            newClosures.forEach(closure -> childOfChild.getClosureManager().addClosure(closure));
        }
    }

    /**
     * Finds all the Closure relating to parents above this child and returns them.
     * Removal must be handled by persistence layer.
     * !TODO method for detaching from a specific parent.
     * */
    @Override
    public List<C> detachFromParents() {
        List<C> closuresAsChild = child.getClosuresAsChild();
        List<C> childNotToSelf = closuresAsChild.stream().filter(c -> !c.getParent().equals(child)).toList();
        Set<N> erstwhileParents = childNotToSelf.stream().map(Closure::getParent).collect(Collectors.toSet());
        List<C> listOfDetachedClosures = child.getClosuresAsParent().stream().map(closure -> closure.getChild().getClosuresAsChild()).flatMap(List::stream).filter(closure -> erstwhileParents.contains(closure.getParent())).collect(Collectors.toCollection(ArrayList::new));
        if (!childNotToSelf.isEmpty()) {
            listOfDetachedClosures.addAll(childNotToSelf);
            closuresAsChild.removeAll(listOfDetachedClosures);
            listOfDetachedClosures.forEach(c -> c.getParent().getClosuresAsParent().remove(c));
        }
        return listOfDetachedClosures;
    }

    public Set<N> getAllNodes() {
        List<C> closuresAsChild = child.getClosuresAsChild();
        List<C> closuresAsParent = child.getClosuresAsParent();
        if (closuresAsChild.size() == 1) {
            HashSet<N> collect = closuresAsParent.stream().map(Closure::getChild).collect(Collectors.toCollection(HashSet::new));
            collect.add(this.child);
            return collect;
        } else {
            return closuresAsChild.stream().filter(c -> c.getParent().getClosuresAsChild().size()==1).map(Closure::getParent).map(ClosureNode::getClosureManager).map(ClosureManagerInterface::getAllNodes).flatMap(Set::stream).collect(Collectors.toSet());
        }
    }

    private void checkIsNotChild(List<C> closuresAsChild, N parent) {
        if (closuresAsChild.size() > 1) {
            System.out.println("Waiting");
            throw new IllegalStateException(String.format("Node {%s} already child of {%s}.", this.child, closuresAsChild.get(0).getParent()));
        }
    }

    protected N getChild() {
        return this.child;
    }

    public N findLocalRoot() {
        return child.getClosuresAsChild()
                .stream()
                .max(Comparator.comparingInt(c -> c.getParent().getClosuresAsParent().size()))
                .map(Closure::getParent)
                .orElse(child);
    }

    public boolean isUniqueRoot() {
        N localChild = getChild();
        if (localChild.getClosuresAsChild().size() > 1) return false;

        List<N> leafNodes = localChild.getClosuresAsParent().stream()
                .map(Closure::getChild)
                .filter(n -> n.getClosuresAsParent().size() == 1)
                .toList();

        return leafNodes.stream()
                .allMatch(n -> compareFurthestParents(n, localChild));

    }

    private boolean compareFurthestParents(N n, N localChild) {
        List<C> list = n.getClosuresAsChild().stream()
                .sorted(Comparator.comparingInt(C::getDepth).reversed())
                .toList();
        C closureDeepest = list.get(0);
        if (list.size() == 1 && closureDeepest.getParent().equals(localChild)) return true;
        C closureSecondDeepest = list.get(1);
        if (closureSecondDeepest.getDepth().equals(closureDeepest.getDepth())) return false;
        else return closureDeepest.getParent().equals(localChild);
    }

    @Override
    public Set<N> getChildren(int depth) {
        return getChild().getClosuresAsParent().stream().filter(c -> c.getDepth().equals(depth)).map(Closure::getChild).collect(Collectors.toSet());
    }

    @Override
    public Set<N> getParents(int depth) {
        return getChild().getClosuresAsChild().stream().filter(c -> c.getDepth().equals(depth)).map(Closure::getParent).collect(Collectors.toSet());
    }

    @Override
    public boolean isNonSelfAncestorOf(N n) {
        boolean isNonSelfAncestorOf = !n.equals(this.child) && this.child.getClosuresAsParent().stream().anyMatch(c -> c.getChild().equals(n));
        return isNonSelfAncestorOf;
    }

    public boolean hasNoChildren() {
        return getChild().getClosuresAsParent().size() == 1 && getChild().getClosuresAsParent().get(0).getChild().equals(getChild());
    }

    public N findFurthestAncestor() {
        return child.getClosuresAsChild()
                .stream()
                .max(Comparator.comparing(Closure::getDepth))
                .map(C::getParent)
                .orElseThrow();
    }
}
