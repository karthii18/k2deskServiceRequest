package com.ideaux.kdesk.service_request.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto{
    UUID userId;
    String firstName;
    String lastName;
    String email;
    String phoneNumber;
    String address;
    String district;
    String state;
    String pinCode;
    UserRole role;
    private UUID profileImage;
    private String imageUrl;
    private String imageName;
    private String imageType;
    private byte[] imageData;
    private boolean isActive=true;
    private List<UUID> serviceCategoryId;
    private String serviceRange;
    private List<ServiceCategoryDto> serviceCategory;
    private String fcmToken1;
}