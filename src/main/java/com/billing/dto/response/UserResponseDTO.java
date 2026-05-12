package com.billing.dto.response;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponseDTO {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private String company;
    private Boolean isActive;
    private String roleName;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}