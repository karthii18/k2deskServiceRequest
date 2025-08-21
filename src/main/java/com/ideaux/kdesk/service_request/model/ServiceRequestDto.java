package com.ideaux.kdesk.service_request.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * DTO for {@link ServiceRequestEntity}
 */
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class ServiceRequestDto {
//    private UUID requestId;
//    private ServiceCategoryDto serviceCategory;
//    private UUID userId;
//    private UUID providerId;
//    @FutureOrPresent(message = "Request date must be today or a future date")
//    @JsonFormat(pattern = "dd-MM-yyyy")
//    private LocalDate requestDate;
//
//    @JsonFormat(pattern = "HH:mm:ss")
//    private LocalTime requestTime;
//    @NotBlank(message = "Address cannot be empty")
//    private String address;
//    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "PIN code must be a valid 6-digit Indian postal code")
//    String pinCode;
//    String city;
//    String landMark;
//    String instructions;
//    Integer rating;
//    private RequestStatus status;
//    private UserDto userInfo;
//    private UserDto providerInfo;
//
//}
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestDto {

    private UUID requestId;
    private ServiceCategoryDto serviceCategory;
    private UUID userId;
    private UUID providerId;

    @FutureOrPresent(message = "Request date must be today or a future date")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate requestDate;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime requestTime;

    @NotBlank(message = "Address cannot be empty")
    private String address;

    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "PIN code must be a valid 6-digit Indian postal code")
    private String pinCode;

    private String city;
    private String landMark;
    private String instructions;
    private Integer rating;

    private RequestStatus status;
    private UserDto userInfo;
    private UserDto providerInfo;
}
