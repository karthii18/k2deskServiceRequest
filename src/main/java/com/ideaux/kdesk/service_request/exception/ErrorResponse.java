package com.ideaux.kdesk.service_request.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Error Response")
public class ErrorResponse {
    @Schema(description = "Error message", example = "Category already exists with this name")
    private String message;


}