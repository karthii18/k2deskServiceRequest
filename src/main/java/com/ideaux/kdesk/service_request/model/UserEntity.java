package com.ideaux.kdesk.service_request.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class UserEntity {


    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String address;
    private String state;
    private String pinCode;
    private String district;
    private String serviceRange;
    private List<UUID> serviceCategoryId;
    private UUID profileImage;
    private UserRole role;
    private boolean isActive;
    private String fcmToken1;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
