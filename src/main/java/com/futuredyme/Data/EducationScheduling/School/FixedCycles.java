package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;

import java.util.Set;

public interface FixedCycles {
    Set<ServiceProductCycle> getFixedCycles(ServiceProductGroup serviceProductGroup);
}
