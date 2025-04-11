package com.ideaux.kdesk.service_request.model;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCategoryDto{

    UUID categoryId;
    @NotBlank(message = "Category Name Cannot be Empty")
    String categoryName;
    double commission;
    String description;
    String tags;
    UUID imageId;
    String imageUrl;
}