package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.entity.ProviderCategory;

import com.ideaux.kdesk.service_request.model.providerCategory.CreateProviderCategory;
import com.ideaux.kdesk.service_request.model.providerCategory.ProviderCategoryDto;
import com.ideaux.kdesk.service_request.service.persistence.ProviderCategoryPersistence;
import com.ideaux.kdesk.service_request.service.persistence.ServiceCategoryPersistence;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProviderCategoryService {
    private final ProviderCategoryPersistence providerCategoryPersistence;
    private final ServiceCategoryPersistence serviceCategoryPersistence;
    private final ModelMapper modelMapper;

    public ProviderCategoryDto create(CreateProviderCategory requestbody) {

        ProviderCategory entity = ProviderCategory.builder()
                .serviceCategoryId(requestbody.getServiceCategoryId())
//                .serviceCategory(serviceCategoryPersistence.getCategory(requestbody.getServiceCategoryId()))
                .providerId(requestbody.getProviderId())
//                .zipCodes(requestbody.getZipCodes())
                .build();
        return modelMapper.map(providerCategoryPersistence.save(entity), ProviderCategoryDto.class);
    }

    public ProviderCategoryDto findById(UUID id) {
        return modelMapper.map(providerCategoryPersistence.findById(id), ProviderCategoryDto.class);
    }

    public List<ProviderCategoryDto> findByProviderId(UUID providerId) {
        return providerCategoryPersistence.findByProviderId(providerId).stream()
                .map(entity -> modelMapper.map(entity, ProviderCategoryDto.class))
                .collect(Collectors.toList());
    }

    @Transactional
    public ProviderCategoryDto addZipCodes(UUID providerCategoryId, List<String> zipCodesToAdd) {
        ProviderCategory providerCategory = providerCategoryPersistence.findById(providerCategoryId);

        if (providerCategory.getZipCodes() == null) {
            providerCategory.setZipCodes(new ArrayList<>());
        }

        providerCategory.getZipCodes().addAll(zipCodesToAdd);
        ProviderCategory updated = providerCategoryPersistence.save(providerCategory);
        return modelMapper.map(updated, ProviderCategoryDto.class);
    }

    @Transactional
    public ProviderCategoryDto removeZipCodes(UUID providerCategoryId, List<String> zipCodesToRemove) {
        ProviderCategory providerCategory = providerCategoryPersistence.findById(providerCategoryId);

        if (providerCategory.getZipCodes() != null) {
            providerCategory.getZipCodes().removeAll(zipCodesToRemove);
        }

        ProviderCategory updated = providerCategoryPersistence.save(providerCategory);
        return modelMapper.map(updated, ProviderCategoryDto.class);
    }

    public List<ProviderCategoryDto> findByZipCode(String zipCode) {
        return providerCategoryPersistence.findByZipCode(zipCode).stream()
                .map(entity -> modelMapper.map(entity, ProviderCategoryDto.class))
                .collect(Collectors.toList());
    }
}