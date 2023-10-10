package com.futuredyme.Functions.EducationScheduling.Carousel;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class CarouselElement<T> {
    private final int elementID;

    private final T mappedElement;
    private final static AtomicInteger elementCounter = new AtomicInteger();

    public CarouselElement(T mappedElement) {
        this.mappedElement = mappedElement;
        elementID = elementCounter.getAndIncrement();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselElement<?> that)) return false;
        return elementID == that.elementID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(elementID);
    }

    public T getMappedElement() {
        return mappedElement;
    }
}
