package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import java.time.LocalDateTime;
import java.util.List;

public record CustomerOrderDto(
        long uid,
        int clientRef,
        boolean closed,
        LocalDateTime dateCreated,
        String typeAsString,

        int type, String comment,
        long customerID,
        long shipToID,
        double deposit,
        double tax,

        double total,
        LocalDateTime lastUpdated,
        LocalDateTime dueDate,
        boolean taxable,

        long salesRepID,
        String referenceNumber,
        double shippingChargeOnOrder,

        String channelTypeAsString,
        int channelType,
        boolean checkedIn,
        String customerName,

        List<OrderLineDTO> orderLines,
        long timeStamp) {

    // Getters and Setters

    public static class OrderLineDTO {
        private double cost;
        private long uid;
        private long itemID;
        private double fullPrice;
        private double price;
        private int quantityOnOrder;
        private long salesRepID;
        private int taxable;
        private String description;
        private int quantityRTD;
        private LocalDateTime lastUpdated;
        private String comment;

        // Getters and Setters
    }

    // Getters and Setters for OrderDTO fields
}


