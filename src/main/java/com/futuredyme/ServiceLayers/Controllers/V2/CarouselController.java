package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.futuredyme.ServiceLayers.Controllers.V2.AbstractCrudControllerForItems.COLLECTION_ID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/carouselGroup/{" + COLLECTION_ID + "}/carousels")
public class CarouselController extends AbstractCrudControllerForItems<CarouselGroup, CarouselGroupDto, UUID, CarouselGroupOption, WorkProjectSeriesSchema> {

    private final CarouselGroupOptionService carouselGroupOptionService;

    @Override
    protected CollectionService<CarouselGroup, CarouselGroupDto, UUID, CarouselGroupOption, WorkProjectSeriesSchema> getService() {
        return null;
    }
}
