package com.airline.entity;

import lombok.Data;

@Data
public class Passenger {
    private Long id;
    private Long userId;
    private String name;
    private String idCard;
    private String phone;
}
