package com.ideaux.kdesk.service_request.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {
    private String categoryName;
    private String description;
    private Double commission;
    private Double totalValue;
    private Double gst;
    private List<String> tags;
}
