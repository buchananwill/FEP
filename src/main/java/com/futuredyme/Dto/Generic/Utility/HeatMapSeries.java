package com.futuredyme.Dto.Generic.Utility;

import java.util.List;

public record HeatMapSeries<IdClass>(IdClass entityId, String id, List<HeatMapDatumWithLabel<IdClass>> data) {

}
