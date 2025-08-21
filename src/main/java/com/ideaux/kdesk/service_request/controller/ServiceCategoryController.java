package com.ideaux.kdesk.service_request.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ideaux.kdesk.service_request.exception.ErrorResponse;
import com.ideaux.kdesk.service_request.model.CreateCategoryRequest;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.service.ServiceCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class ServiceCategoryController {
    private final ServiceCategoryService serviceCategoryService;
//    @Operation(summary = "Create Category", description = "Create Service Category")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "201", description = "Registered Successfully", useReturnTypeSchema = true),
//            @ApiResponse(responseCode = "400", description = "Invalid input",content = @Content(mediaType = "application/json",
//                    schema = @Schema(implementation = ErrorResponse.class))),
//            @ApiResponse(responseCode = "409", description = "Category Already Exists",content = @Content(mediaType = "application/json",
//                    schema = @Schema(implementation = ErrorResponse.class)))
//    })
//    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @ResponseStatus(HttpStatus.CREATED)
//    public ServiceCategoryDto createCategory(
//            @RequestPart(name = "categoryData") @Valid ServiceCategoryDto serviceCategoryDto,
//            @RequestPart("image") MultipartFile image
//    ) throws IOException {
//
//        return serviceCategoryService.createCategory(serviceCategoryDto, image);
//    }
    @Operation(summary = "Create Category", description = "Create Service Category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Registered Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input",content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Category Already Exists",content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(path="/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceCategoryDto createCategoryTest(
            @RequestPart("category") String categoryRequest,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        CreateCategoryRequest category = objectMapper.readValue(categoryRequest, CreateCategoryRequest.class);
        ServiceCategoryDto dto = ServiceCategoryDto.builder()
                .categoryName(category.getCategoryName())
                .description(category.getDescription())
                .commission(category.getCommission())
                .gst(category.getGst())
                .totalValue(category.getTotalValue())
                .tags(category.getTags())
                .build();

        return serviceCategoryService.createCategory(dto, image);
    }

    @Operation(summary = "get All Category", description = "Get All Service Category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = " Success"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public Page<ServiceCategoryDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ){
        return serviceCategoryService.getAllCategories(page, size);
    }

    @Operation(summary = "get Category By Id", description = "Get  Service Category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = " Success"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceCategoryDto getCategoryById(
            @PathVariable UUID categoryId){
        return serviceCategoryService.getCategory(categoryId);
    }

    @GetMapping("/all/{categoryIds}")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceCategoryDto> getAllCategoryById(
            @PathVariable List<UUID> categoryIds){
        return serviceCategoryService.getAllCategory(categoryIds);
    }

//    @Operation(summary = "Delete a Category By Id", description = "Get  Service Category")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200",description = " Success"),
//            @ApiResponse(responseCode = "400", description = "Invalid input"),
//    })
//    @DeleteMapping("/{categoryId}")
//    @ResponseStatus(HttpStatus.OK)
//    public String deleteCategory(
//            @PathVariable UUID categoryId){
//         serviceCategoryService.deleteCategory(categoryId);
//         return  "Deleted Successfully";
//    }

    @Operation(summary = "Delete a Category By Id", description = "Get  Service Category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable UUID categoryId) {
        serviceCategoryService.deleteCategory(categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Category deleted successfully");
        response.put("categoryId", categoryId);

        return ResponseEntity.ok(response);
    }

    @PutMapping(path = "/update/{categoryId}")
    public ServiceCategoryDto updateCategory(
            @PathVariable UUID categoryId,
            @RequestPart("category") String categoryRequest,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        CreateCategoryRequest category = objectMapper.readValue(categoryRequest, CreateCategoryRequest.class);

        ServiceCategoryDto dto = ServiceCategoryDto.builder()
                .categoryId(categoryId)
                .categoryName(category.getCategoryName())
                .description(category.getDescription())
                .commission(category.getCommission())
                .gst(category.getGst())
                .totalValue(category.getTotalValue())
                .tags(category.getTags())
                .build();

        return serviceCategoryService.updateCategory(dto, image);
    }



}
