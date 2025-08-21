package com.ideaux.kdesk.service_request.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewDto {
    private UUID reviewId;
    private UUID userId;
    private UUID providerId;
    private UUID requestedId;
    private String review;
    private Integer rating;
    private UserDto userInfo;
    private UserDto providerInfo;
}