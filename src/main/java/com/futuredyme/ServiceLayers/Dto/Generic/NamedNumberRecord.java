package com.futuredyme.ServiceLayers.Dto.Generic;

import java.util.Map;

/**
 * Provide documentation at the point of use to explain the data being transferred.
 * */
public record NamedNumberRecord(String name, Map<String, Integer> stringIntegerMap)  {
}
