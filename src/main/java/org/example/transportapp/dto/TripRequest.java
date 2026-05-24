package org.example.transportapp.dto;

import lombok.Data;

@Data
public class TripRequest {
    private String pickupAddress;
    private String dropoffAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    private String itemDescription;
    private Double itemWeight;
    private String vehicleType;
}