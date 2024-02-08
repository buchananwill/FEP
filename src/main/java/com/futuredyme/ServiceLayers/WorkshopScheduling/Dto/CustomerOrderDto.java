package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.javatozod.GenerateZodSchema;

import java.time.LocalDateTime;
import java.util.List;

@GenerateZodSchema
public record CustomerOrderDto(
        @JsonProperty("Uid") long uid,
        @JsonProperty("ClientRef") int clientRef,
        @JsonProperty("Closed") boolean closed,
        @JsonProperty("DateCreated") LocalDateTime dateCreated,
        @JsonProperty("TypeAsString") String typeAsString,
        @JsonProperty("Type") int type,
        @JsonProperty("Comment") String comment,
        @JsonProperty("CustomerID") long customerId,
        @JsonProperty("ShipToID") long shipToId,
        @JsonProperty("Deposit") double deposit,
        @JsonProperty("Tax") double tax,
        @JsonProperty("Total") double total,
        @JsonProperty("LastUpdated") LocalDateTime lastUpdated,
        @JsonProperty("DueDate") LocalDateTime dueDate,
        @JsonProperty("Taxable") boolean taxable,
        @JsonProperty("SalesRepID") long salesRepId,
        @JsonProperty("ReferenceNumber") String referenceNumber,
        @JsonProperty("ShippingChargeOnOrder") double shippingChargeOnOrder,
        @JsonProperty("ChannelTypeAsString") String channelTypeAsString,
        @JsonProperty("ChannelType") int channelType,
        @JsonProperty("CheckedIn") Boolean checkedIn,
        @JsonProperty("CustomerName") String customerName,
        @JsonProperty("OrderLines") List<OrderLineDto> orderLines,
        @JsonProperty("TimeStamp") long timeStamp) {

    // Getters and Setters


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
}


