package com.ideaux.kdesk.service_request.controller;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import com.ideaux.kdesk.service_request.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/ServiceRequest")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    @Operation(summary = "Create a Service Request", description = "Create Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestDto createRequest(
            @RequestBody(required = true) @Valid ServiceRequestDto requestBody
    ){
        return serviceRequestService.create(requestBody);
    }

    @Operation(summary = "Get All Service Request", description = "Get All Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceRequestDto> getAllServiceRequest(
    ){
        return serviceRequestService.findAll();
    }
    @Operation(summary = "Get All Service Request for a User", description = "Get All Service Request for a User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceRequestDto> getAllServiceRequestBy(
            @PathVariable("userId") UUID userId
    ){
        return serviceRequestService.findByUser(userId);
    }
    @Operation(summary = "Get All Service Request for a provider", description = "Get All Service Request for a provider")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/provider/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceRequestDto> getAllServiceRequestByProvider(
            @PathVariable("providerId") UUID providerId
    ){
        return serviceRequestService.findByProvider(providerId);
    }

    @Operation(summary = "Get A Service Request", description = "Get A Service Request by Request Id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/{requestId}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto getAllServiceRequest(
            @PathVariable UUID requestId
    ){
        return serviceRequestService.findById(requestId);
    }

    @Operation(summary = "Accept a Service Request", description = "Accept A Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PutMapping("{requestId}/accept/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto acceptServiceRequest(
           @PathVariable("requestId")UUID requestId,
           @PathVariable("providerId")UUID providerId
    ){
        return serviceRequestService.acceptRequest(requestId, providerId);
    }
    @Operation(summary = "Update A Service Request", description = "Update A Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PutMapping()
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto updateServiceRequest(
            @RequestBody(required = true) @Valid ServiceRequestDto requestBody
    ){
        return serviceRequestService.update(requestBody);
    }

    @Operation(summary = "Get A Service Request", description = "Get A Service Request by Request Id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = "created Successfully",useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PutMapping("/{requestId}/{status}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto updateStatus(
           @PathVariable UUID requestId,
           @PathVariable RequestStatus status
    ){
        return serviceRequestService.updateStatus(requestId,status);
    }




}
