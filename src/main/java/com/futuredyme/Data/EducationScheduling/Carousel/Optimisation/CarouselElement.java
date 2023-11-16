package com.futuredyme.Data.EducationScheduling.Carousel.Optimisation;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class CarouselElement<T> {
    private final int elementId;

    private final T mappedElement;
    private final static AtomicInteger elementCounter = new AtomicInteger();

    public CarouselElement(T mappedElement) {
        this.mappedElement = mappedElement;
        elementId = elementCounter.getAndIncrement();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselElement<?> that)) return false;
        return elementId == that.getElementId();
    }

    private int getElementId() {
        return elementId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(elementId);
    }

    public T getMappedElement() {
        return mappedElement;
    }
}
