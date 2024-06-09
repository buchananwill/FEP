package com.futuredyme.Dto.Generic.Utility;

import java.util.List;

public record ChordMapWithMetaData<MetaData>(MetaData metaData, List<List<Integer>> chordMapData) {
}
