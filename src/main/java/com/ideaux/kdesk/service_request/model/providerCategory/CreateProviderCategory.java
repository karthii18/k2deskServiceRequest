package com.ideaux.kdesk.service_request.model.providerCategory;

import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateProviderCategory {
    UUID providerCategoryId;
    @NotNull(message = "Provider category cannot be null")
    UUID providerId;
    @NotNull(message = "Service category Should select")
    UUID serviceCategoryId;
    List<String> zipCodes;
}
