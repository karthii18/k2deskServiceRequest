package com.ideaux.kdesk.service_request.controller;

import com.ideaux.kdesk.service_request.entity.ProviderCategory;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.model.providerCategory.CreateProviderCategory;
import com.ideaux.kdesk.service_request.model.providerCategory.ProviderCategoryDto;
import com.ideaux.kdesk.service_request.service.ProviderCategoryService;
import com.ideaux.kdesk.service_request.service.ServiceCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/provider-categories")
@RequiredArgsConstructor
public class ProviderCategoryController {
    private final ProviderCategoryService providerCategoryService;
    private final ServiceCategoryService serviceCategoryService;

//    @PostMapping("/debug")
//    public ResponseEntity<?> debugRequestBody(HttpServletRequest request) throws IOException {
//        StringBuilder requestBody = new StringBuilder();
//        BufferedReader reader = request.getReader();
//        String line;
//        while ((line = reader.readLine()) != null) {
//            requestBody.append(line);
//        }
//
//        System.out.println("Raw request body: " + requestBody.toString());
//        return ResponseEntity.ok().build();
//    }
    @Operation(summary = "Create a Provider Category", description = "Create Provider Category with zip codes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProviderCategoryDto createProviderCategory(
            @RequestBody(required = true)  CreateProviderCategory requestBody
    ) {
        return providerCategoryService.create(requestBody);
    }

    @Operation(summary = "Get Provider Category by ID", description = "Retrieves Provider Category details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved"),
            @ApiResponse(responseCode = "404", description = "Provider Category not found")
    })
    @GetMapping("/{id}")
    public ProviderCategoryDto getProviderCategoryById(@PathVariable UUID id) {
        return providerCategoryService.findById(id);
    }

    @GetMapping("/category/{userId}/{categoryId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void saveCategoryById(@PathVariable UUID userId, @PathVariable List<UUID> categoryId){
        for (UUID id : categoryId) {
            ServiceCategoryDto category = serviceCategoryService.getCategory(id);
            if(category!=null) {
                CreateProviderCategory provider = new CreateProviderCategory();
                provider.setProviderId(userId);
                provider.setServiceCategoryId(category.getCategoryId());
                providerCategoryService.create(provider);
            }
        }
    }

    @Operation(summary = "Get Provider Categories by Provider ID", description = "Retrieves all categories for a provider")
    @GetMapping("/provider/{providerId}")
    public List<ProviderCategoryDto> getByProviderId(@PathVariable UUID providerId) {
        return providerCategoryService.findByProviderId(providerId);
    }

    @Operation(summary = "Add zip codes to a Provider Category", description = "Updates Provider Category with additional zip codes")
    @PutMapping("/{id}/zipcodes/add")
    public ProviderCategoryDto addZipCodes(
            @PathVariable UUID id,
            @RequestBody List<String> zipCodes) {
        return providerCategoryService.addZipCodes(id, zipCodes);
    }

    @Operation(summary = "Remove zip codes from a Provider Category", description = "Updates Provider Category by removing zip codes")
    @PutMapping("/{id}/zipcodes/remove")
    public ProviderCategoryDto removeZipCodes(
            @PathVariable UUID id,
            @RequestBody List<String> zipCodes) {
        return providerCategoryService.removeZipCodes(id, zipCodes);
    }

    @Operation(summary = "Find Provider Categories by zip code", description = "Retrieves all Provider Categories that serve a specific zip code")
    @GetMapping("/by-zipcode/{zipCode}")
    public List<ProviderCategoryDto> findByZipCode(@PathVariable String zipCode) {
        return providerCategoryService.findByZipCode(zipCode);
    }
}