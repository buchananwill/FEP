package com.futuredyme.Sandbox.SchoolGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.CarouselOrderSummaryDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class InitCarouselOrdersFromJson extends AbstractInitFromJson<CarouselOrderSummaryDto, CarouselOrder>{


    private final ObjectMapper objectMapper;
    private final CarouselOrderService carouselOrderService;


    public InitCarouselOrdersFromJson(@Qualifier("objectMapper") ObjectMapper objectMapper, CarouselOrderService carouselOrderService) {
        super();
        this.objectMapper = objectMapper;
        this.carouselOrderService = carouselOrderService;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<CarouselOrderSummaryDto>> typeReference = new TypeReference<>() {};
        List<CarouselOrderSummaryDto> carouselOrderDtoList = objectMapper.readValue(jsonStream, typeReference);
        carouselOrderService.postCarouselOrdersForNewUsers(carouselOrderDtoList);
    }
}
