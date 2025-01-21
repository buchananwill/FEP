package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.CycleSubspansWithIndexAndDayOrdinalDto;
import com.futuredyme.EntityViews.time.CycleSubspansWithIndexAndDayOrdinal;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CycleSubspansWithIndexAndDayOrdinalMapper {

    CycleSubspansWithIndexAndDayOrdinalDto toDto(CycleSubspansWithIndexAndDayOrdinal cycleSubspansWithIndexAndDayOrdinal);


}