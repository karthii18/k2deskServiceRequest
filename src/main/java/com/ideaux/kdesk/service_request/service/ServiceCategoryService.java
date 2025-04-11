package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.entity.ImageEntity;
import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.repository.ImageRepository;
import com.ideaux.kdesk.service_request.service.persistence.ServiceCategoryPersistence;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServiceCategoryService {

    private final ServiceCategoryPersistence serviceCategoryPersistence;
    private final ModelMapper modelMapper;
    private final ImageRepository imageRepository;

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

    public List<ServiceCategoryDto> getAllCategories() {
        return serviceCategoryPersistence.getAllCategories()
                .stream()
                .map((element) -> modelMapper.map(element, ServiceCategoryDto.class))
                .toList();
    }

    public ServiceCategoryDto getCategory(UUID categoryId) {
        return modelMapper.map(serviceCategoryPersistence.getCategory(categoryId), ServiceCategoryDto.class);
    }

    public void deleteCategory(UUID categoryId) {
        serviceCategoryPersistence.deleteCategory(categoryId);
    }
}
