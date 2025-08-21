package com.ideaux.kdesk.service_request.model;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.io.Serializable;
import java.util.List;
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
    double totalValue;
    double gst;
    String description;
    List<String> tags;
    UUID imageId;
    String imageUrl;
    private String imageName;
    private String imageType;
    private byte[] imageData;
    private boolean isActive;
}