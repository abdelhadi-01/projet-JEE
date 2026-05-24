package org.example.transportapp.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TripResponse {
    private Long id;
    private String pickupAddress;
    private String dropoffAddress;
    private String itemDescription;
    private Double itemWeight;
    private String vehicleType;
    private String status;
    private Double price;
    private LocalDateTime createdAt;
    private String clientName;
    private String driverName;
    private boolean success;
    private String message;

    public TripResponse() {
        this.success = false;
    }
}