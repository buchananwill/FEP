package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;

import java.util.function.Supplier;

public class BoxSupplier implements Supplier<NoOverlapDomainBox> {

    private final CycleDomainFactory cycleDomainFactory;

    public BoxSupplier(CycleDomainFactory cycleDomainFactory) {
        this.cycleDomainFactory = cycleDomainFactory;
    }

    @Override
    public NoOverlapDomainBox get() {
        return new NoOverlapDomainBox(cycleDomainFactory.createDomains());
    }
}
