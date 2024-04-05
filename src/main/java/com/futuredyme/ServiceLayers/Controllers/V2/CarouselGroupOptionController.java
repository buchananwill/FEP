package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/carouselGroup/{collectionId}/carouselGroupOptions")
public class CarouselGroupOptionController extends AbstractCrudControllerForItems<CarouselGroup, CarouselGroupDto, UUID, CarouselGroupOption, WorkProjectSeriesSchema> {
    @Override
    protected CollectionService<CarouselGroup, CarouselGroupDto, UUID, CarouselGroupOption, WorkProjectSeriesSchema> getService() {
        return null;
    }
}
