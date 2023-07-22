package com.futuredyme.Data.Auction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lot<E> {
    private final Set<Biddable<E>> forSaleElements;

    private final Set<Biddable<E>> soldElements;

    public Lot(Set<Biddable<E>> forSaleElements) {
        this.forSaleElements = forSaleElements;
        soldElements = new HashSet<>();
    }

    public void sellElement(Biddable<E> element) {
        if (forSaleElements.remove(element)) {
            soldElements.add(element);
        } else throw new IllegalStateException("Cannot sell " + element + " wasn't for sale.");
    }

    public int countUnsoldElements() {
        return forSaleElements.size();
    }


    public Set<Biddable<E>> getSoldElements() {
        return soldElements;
    }

    public Set<Biddable<E>> getForSaleElements() {
        return new HashSet<>(forSaleElements);
    }

    public void sellAll(List<Biddable<E>> soldElements) {
        soldElements.forEach(this::sellElement);
    }

    public void reList(Biddable<E> biddable) {
        soldElements.remove(biddable);
        forSaleElements.add(biddable);
    }
}
