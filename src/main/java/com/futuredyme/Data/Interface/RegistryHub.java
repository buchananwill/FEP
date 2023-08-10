package com.futuredyme.Data.Interface;

import com.futuredyme.Data.EducationScheduling.Cycle.SimpleRegistryQueries;


public interface RegistryHub {

    <T> SimpleRegistryQueries<T> getSimpleQueries(Class<T> registryClass);

}
