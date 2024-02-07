package com.futuredyme.Data.Domain.EducationScheduling.Carousel.Optimisation;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class CarouselElement<T> {
    private final int id;

    private final T mappedElement;
    private final static AtomicInteger elementCounter = new AtomicInteger();

    public CarouselElement(T mappedElement) {
        this.mappedElement = mappedElement;
        id = elementCounter.getAndIncrement();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselElement<?> that)) return false;
        return id == that.getId();
    }

    private int getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public T getMappedElement() {
        return mappedElement;
    }
}
