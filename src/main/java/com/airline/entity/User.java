package com.airline.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String role;
    private String realName;
    private String phone;
    private LocalDateTime createdAt;
}
