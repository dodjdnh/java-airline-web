package com.airline.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TicketOrder {
    private Long id;
    private String orderNo;
    private String ticketNo;
    private Long userId;
    private Long passengerId;
    private Long flightId;
    private String cabinType;
    private BigDecimal price;
    private String status;
    private String remark;
    private LocalDateTime createdAt;

    // Joined display fields
    private String flightNo;
    private String origin;
    private String destination;
    private LocalDateTime departTime;
    private String passengerName;
    private String username;
}
