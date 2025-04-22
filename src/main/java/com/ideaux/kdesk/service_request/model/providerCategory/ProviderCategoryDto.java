package com.ideaux.kdesk.service_request.model.providerCategory;

import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import lombok.*;

import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link com.ideaux.kdesk.service_request.entity.ProviderCategory}
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProviderCategoryDto  {
    UUID providerCategoryId;
    UUID providerId;
    ServiceCategoryDto serviceCategory;
    List<String> zipCodes;
}