package com.ideaux.kdesk.service_request.controller;

import com.ideaux.kdesk.service_request.entity.ImageEntity;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.service.ImageService;
import com.ideaux.kdesk.service_request.service.persistence.ImageServicePersistence;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("image")
public class ImageController {
    @Autowired
    public  ImageService imageService;

    @Operation(summary = "get Category By Id", description = "Get  Service Category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",description = " Success"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/{imageId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<byte[]> getCategoryById(
            @PathVariable UUID imageId){
     ImageEntity image=imageService.findById(imageId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(image.getImageType()));
        return new ResponseEntity<>(image.getImageData(), headers, HttpStatus.OK);
    }
}
