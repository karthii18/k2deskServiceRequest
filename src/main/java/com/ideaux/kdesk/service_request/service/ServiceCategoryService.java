package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.entity.ImageEntity;
import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import com.ideaux.kdesk.service_request.exception.BadRequestException;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.repository.ImageRepository;
import com.ideaux.kdesk.service_request.service.persistence.ServiceCategoryPersistence;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ServiceCategoryService {

    private final ServiceCategoryPersistence serviceCategoryPersistence;
    private final ModelMapper modelMapper;
    private final ImageRepository imageRepository;
    private final ImageService imageService;

    @Transactional
    public ServiceCategoryDto createCategory(ServiceCategoryDto serviceCategoryDto,
                                             MultipartFile image) throws IOException {
        ImageEntity imageEntity=  ImageEntity.builder()
                .imageName(image.getOriginalFilename())
                .imageType(image.getContentType())
                .imageUrl(null)
                .imageData(image.getBytes())
                .build();
        imageEntity=imageRepository.save(imageEntity);
        serviceCategoryDto.setImageId(imageEntity.getImageId());

        return modelMapper.map(
        serviceCategoryPersistence
                .createCategory(modelMapper.map(serviceCategoryDto, ServiceCategoryEntity.class)),
                ServiceCategoryDto.class
        );
    }

    public Page<ServiceCategoryDto> getAllCategories(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ServiceCategoryEntity> entities = serviceCategoryPersistence.getAllCategories(pageable);
        // Collect all imageIds from the page
        List<UUID> imageIds = entities.stream()
                .map(ServiceCategoryEntity::getImageId)
                .filter(id -> id != null)
                .toList();
        // Batch fetch all images
        Map<UUID, ImageEntity> imageMap = imageRepository.findAllById(imageIds)
                .stream()
                .collect(java.util.stream.Collectors.toMap(ImageEntity::getImageId, img -> img));
        return entities.map(entity -> {
            ServiceCategoryDto dto = modelMapper.map(entity, ServiceCategoryDto.class);
            if (entity.getImageId() != null) {
                ImageEntity image = imageMap.get(entity.getImageId());
                if (image != null) {
                    dto.setImageUrl(image.getImageUrl());
                    dto.setImageName(image.getImageName());
                    dto.setImageType(image.getImageType());
                    dto.setImageData(image.getImageData());
                }
            }
            return dto;
        });
    }


    public ServiceCategoryDto getCategory(UUID categoryId) {
        ServiceCategoryDto category=modelMapper.map(serviceCategoryPersistence.getCategory(categoryId), ServiceCategoryDto.class);
        ImageEntity image=imageService.findById(category.getImageId());
        if(image!=null) {
            category.setImageData(image.getImageData());
            category.setImageType(image.getImageType());
            category.setImageName(image.getImageName());
            category.setImageUrl(image.getImageUrl());
        }
        return category;
    }

    public void deleteCategory(UUID categoryId) {
        serviceCategoryPersistence.deleteCategory(categoryId);
    }

    public List<ServiceCategoryDto> getAllCategory(List<UUID> categoryIds) {
        return serviceCategoryPersistence.getAllCategoriesByIds(categoryIds)
                .stream()
                .map(entity -> {
                    ServiceCategoryDto dto = modelMapper.map(entity, ServiceCategoryDto.class);
                    if (entity.getImageId() != null) {
                        ImageEntity image = imageRepository.findById(entity.getImageId()).orElse(null);
                        if (image != null) {
                            dto.setImageUrl(image.getImageUrl());
                            dto.setImageName(image.getImageName());
                            dto.setImageType(image.getImageType());
                            dto.setImageData(image.getImageData());
                        }
                    }
                    return dto;
                })
                .toList();
    }

    @Transactional
    public ServiceCategoryDto updateCategory(ServiceCategoryDto serviceCategoryDto,
                                             MultipartFile image) throws IOException {
        // Fetch the existing category entity
        ServiceCategoryEntity existingEntity = serviceCategoryPersistence
                .getCategory(serviceCategoryDto.getCategoryId());

        if (image != null && !image.isEmpty()) {
            ImageEntity imageEntity = ImageEntity.builder()
                    .imageName(image.getOriginalFilename())
                    .imageType(image.getContentType())
                    .imageUrl(null)
                    .imageData(image.getBytes())
                    .build();
            imageEntity = imageRepository.save(imageEntity);
            serviceCategoryDto.setImageId(imageEntity.getImageId());
        }

        // Update the fields
        existingEntity.setCategoryName(serviceCategoryDto.getCategoryName());
        existingEntity.setDescription(serviceCategoryDto.getDescription());
        existingEntity.setCommission(serviceCategoryDto.getCommission());
        existingEntity.setTags(serviceCategoryDto.getTags());
        existingEntity.setTotalValue(serviceCategoryDto.getTotalValue());
        existingEntity.setGst(serviceCategoryDto.getGst());

        if (serviceCategoryDto.getImageId() != null) {
            existingEntity.setImageId(serviceCategoryDto.getImageId());
        }
        // Save and return
        return modelMapper.map(
                serviceCategoryPersistence.updateCategory(existingEntity),
                ServiceCategoryDto.class
        );
    }

}
