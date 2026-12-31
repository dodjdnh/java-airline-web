package com.airline.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Flight {
    private Long id;
    private String flightNo;
    private String origin;
    private String destination;
    private LocalDateTime departTime;
    private LocalDateTime arriveTime;
    private BigDecimal ecoPrice;
    private Integer ecoSeats;
    private BigDecimal busPrice;
    private Integer busSeats;
    private String status;
}
