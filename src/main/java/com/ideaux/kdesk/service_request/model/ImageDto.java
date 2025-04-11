package com.ideaux.kdesk.service_request.model;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.ideaux.kdesk.service_request.entity.ImageEntity}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageDto  {
    UUID imageId;
    String imageName;
    String imageType;
    String imageUrl;
}