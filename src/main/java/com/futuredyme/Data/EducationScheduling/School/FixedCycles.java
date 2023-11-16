package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import java.util.Set;

public interface FixedCycles {
    Set<ServiceProductCycle> getFixedCycles(ServiceProductType serviceProductGroup);
}
