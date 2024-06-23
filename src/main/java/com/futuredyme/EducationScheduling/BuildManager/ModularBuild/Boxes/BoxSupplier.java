package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.CycleDomainFactory;

import java.util.function.Supplier;

import static com.futuredyme.EducationScheduling.Boxes.BoxTools.OrgToCycleBoxAssigner.STANDARD_DOMAIN_SIZE;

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
