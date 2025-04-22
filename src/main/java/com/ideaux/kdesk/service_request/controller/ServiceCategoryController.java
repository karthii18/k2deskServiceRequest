package com.ideaux.kdesk.service_request.controller;

import com.ideaux.kdesk.service_request.exception.ErrorResponse;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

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
    @PostMapping(path="/create",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceCategoryDto createCategoryTest(
            @RequestParam("categoryName") String categoryName,
            @RequestParam("description") String description,
            @RequestParam("commission") Double commission,
            @RequestParam("tags") String tags,
            @Parameter(
                    description = "Image file to be uploaded (JPG, PNG, etc.)",
                    required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
            )
            @RequestParam("image") MultipartFile image
    ) throws IOException {
        ServiceCategoryDto dto = ServiceCategoryDto.builder()
                .categoryName(categoryName)
                .description(description)
                .commission(commission)
                .tags(tags)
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
    public List<ServiceCategoryDto> getAll(){
        return serviceCategoryService.getAllCategories();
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

    @Operation(summary = "Delete a Category By Id", description = "Get  Service Category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = " Success"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public String deleteCategory(
            @PathVariable UUID categoryId){
         serviceCategoryService.deleteCategory(categoryId);
         return  "Deleted Successfully";
    }
}
