package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.entity.ProviderCategory;
import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.repository.ProviderCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.PROVIDER_CATEGORY_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ProviderCategoryPersistence {
    private final ProviderCategoryRepository providerCategoryRepository;


    public ProviderCategory save(ProviderCategory entity) {
        return providerCategoryRepository.save(entity);
    }

    public ProviderCategory findById(UUID id) {
        return providerCategoryRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(PROVIDER_CATEGORY_NOT_FOUND));
    }

    public List<ProviderCategory> findByProviderId(UUID providerId) {
        return providerCategoryRepository.findByProviderId(providerId);
    }

    public List<ProviderCategory> findByZipCode(String zipCode) {
        return providerCategoryRepository.findByZipCode(zipCode);
    }

    public List<ProviderCategory> findByServiceCategory(ServiceCategoryEntity serviceCategory) {
        return providerCategoryRepository.findByServiceCategoryId(serviceCategory.getCategoryId());
    }
}