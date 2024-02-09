package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.javatozod.GenerateZodSchema;

import java.time.LocalDateTime;

@GenerateZodSchema
public record OrderLineDto(
        @JsonProperty("Cost") double cost,
        @JsonProperty("Uid") long uid,
        @JsonProperty("ItemID") long itemId,
        @JsonProperty("FullPrice") double fullPrice,
        @JsonProperty("Price") double price,
        @JsonProperty("QuantityOnOrder") int quantityOnOrder,
        @JsonProperty("SalesRepID") long salesRepId,
        @JsonProperty("Taxable") int taxable,
        @JsonProperty("Description") String description,
        @JsonProperty("QuantityRTD") int quantityRTD,
        @JsonProperty("LastUpdated") LocalDateTime lastUpdated,
        @JsonProperty("Comment") String comment
) {
}

