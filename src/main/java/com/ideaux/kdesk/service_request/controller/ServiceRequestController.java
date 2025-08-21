package com.ideaux.kdesk.service_request.controller;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.entity.TermsAndConditions;
import com.ideaux.kdesk.service_request.model.CountList;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import com.ideaux.kdesk.service_request.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.sqm.mutation.internal.cte.CteInsertStrategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/ServiceRequest")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    @Operation(summary = "Create a Service Request", description = "Create Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestDto createRequest(
            @RequestBody(required = true) @Valid ServiceRequestDto requestBody
    ) {
        return serviceRequestService.create(requestBody);
    }

    @Operation(summary = "Get All Service Request", description = "Get All Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Page<ServiceRequestDto>> getAllServiceRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<ServiceRequestDto> result = serviceRequestService.findAll(pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/all/byStatus")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, List<ServiceRequestDto>> getAllServiceRequestByStatus() {
        return serviceRequestService.findRequestedAndCompleted();
    }

    @GetMapping("/all/count/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public CountList getAllCountByStatus(@PathVariable("providerId") UUID providerId){
        return serviceRequestService.getAllCount(providerId);

    }

    @Operation(summary = "Get All Service Request for a User", description = "Get All Service Request for a User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public Page<ServiceRequestDto> getAllServiceRequestBy(
            @PathVariable("userId") UUID userId,
            @RequestParam(value = "page", required = false, defaultValue = "0") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return serviceRequestService.findByUser(userId,pageable);
    }

    @Operation(summary = "Get All Service Request for a provider", description = "Get All Service Request for a provider")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/provider/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceRequestDto> getAllServiceRequestByProvider(
            @PathVariable("providerId") UUID providerId
    ) {
        return serviceRequestService.findByProvider(providerId);
    }

    @Operation(summary = "Get A Service Request", description = "Get A Service Request by Request Id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/{requestId}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto getAllServiceRequest(
            @PathVariable UUID requestId
    ) {
        return serviceRequestService.findById(requestId);
    }

    @Operation(summary = "Accept a Service Request", description = "Accept A Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PutMapping("{requestId}/accept/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto acceptServiceRequest(
            @PathVariable("requestId") UUID requestId,
            @PathVariable("providerId") UUID providerId,
            @RequestParam("status") RequestStatus status
    ) {
        return serviceRequestService.acceptRequest(requestId, providerId, status);
    }

    @Operation(summary = "Update A Service Request", description = "Update A Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PutMapping()
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto updateServiceRequest(
            @RequestBody(required = true) @Valid ServiceRequestDto requestBody
    ) {
        return serviceRequestService.update(requestBody);
    }

    @Operation(summary = "Get A Service Request", description = "Get A Service Request by Request Id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PutMapping("/{requestId}/{status}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto updateStatus(
            @PathVariable UUID requestId,
            @PathVariable RequestStatus status
    ) {
        return serviceRequestService.updateStatus(requestId, status);
    }

    @GetMapping("/all/request/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, List<ServiceRequestDto>> getAllServiceRequestByRequested(@PathVariable UUID userId) {
        return serviceRequestService.findByStatus(userId);
    }

    @GetMapping("/serviceStatus/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ServiceRequestDto> getAllServiceRequestCompletedByProvider(
            @PathVariable("providerId") UUID providerId,
            @RequestParam("status") RequestStatus status
    ) {
        return serviceRequestService.findByProviderByStatus(providerId, status);
    }

    @PutMapping("/{requestId}/cancel")
    @Operation(summary = "Cancel a service request",
            description = "Allows a user to cancel their own service request if it hasn't been accepted yet")
    public ResponseEntity<ServiceRequestDto> cancelServiceRequest(
            @PathVariable UUID requestId,
            @RequestParam UUID userId) {
        return ResponseEntity.ok(serviceRequestService.cancelRequest(requestId, userId));
    }

    @Operation(summary = "Reject a Service Request", description = "Reject a Service Request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request rejected successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input or cannot reject the request"),
            @ApiResponse(responseCode = "404", description = "Request not found")
    })
    @PutMapping("{requestId}/reject/{providerId}")
    @ResponseStatus(HttpStatus.OK)
    public ServiceRequestDto rejectServiceRequest(
            @Parameter(description = "ID of the request to reject") @PathVariable("requestId") UUID requestId,
            @Parameter(description = "ID of the provider rejecting the request") @PathVariable("providerId") UUID providerId
    ) {
        return serviceRequestService.rejectRequest(requestId, providerId);
    }

    @PostMapping(path = "/terms_conditions/upload")
//    @ResponseStatus(HttpStatus.CREATED)
    public String createCategoryTest(@RequestPart(value = "document", required = false)
                                                 MultipartFile document) throws IOException {
        return serviceRequestService.addTermsAndConditions(document);
    }


    @GetMapping("/terms_conditions")
    public ResponseEntity<byte[]>  getAllTermsConditions() {
        return serviceRequestService.getAllTermsAndConditions();
    }


    @DeleteMapping("/terms_conditions/delete")
    public String deleteTermsAndConditions() {
        return serviceRequestService.deleteAllTermsAndConditions();
    }

}