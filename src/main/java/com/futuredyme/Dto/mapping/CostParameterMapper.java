package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Schedule.CostParameter;
import com.futuredyme.Dto.CostParameterDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CostParameterMapper {


    @Mapping(source = "schedule.id", target = "scheduleId")
    CostParameterDto toDto(CostParameter costParameter);


}