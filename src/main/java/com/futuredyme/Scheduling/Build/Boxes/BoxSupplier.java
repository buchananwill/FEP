package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;

import java.util.function.Supplier;

import static com.futuredyme.Scheduling.Boxes.BoxTools.OrgToCycleBoxAssigner.STANDARD_DOMAIN_SIZE;

public class BoxSupplier implements Supplier<NoOverlapDomainBox> {

    private final CycleDomainFactory cycleDomainFactory;

    public BoxSupplier(CycleDomainFactory cycleDomainFactory) {
        this.cycleDomainFactory = cycleDomainFactory;
    }

    @Override
    public NoOverlapDomainBox get() {
        return new NoOverlapDomainBox(cycleDomainFactory.createDomains(STANDARD_DOMAIN_SIZE));
    }
}
