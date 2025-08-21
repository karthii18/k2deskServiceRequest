package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import com.ideaux.kdesk.service_request.exception.BadRequestException;
import com.ideaux.kdesk.service_request.exception.DuplicateRecordException;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.repository.ServiceCategoryRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.CATEGORY_NOT_FOUND;
import static com.ideaux.kdesk.service_request.constants.ErrorMessage.DUPLICATE_CATEGORY;

@Service
@RequiredArgsConstructor
public class ServiceCategoryPersistence {
    private final ServiceCategoryRepository serviceCategoryRepository;

    public ServiceCategoryEntity createCategory(ServiceCategoryEntity requestBody) {

        if (serviceCategoryRepository.existsByCategoryNameAndDeletedFalse(requestBody.getCategoryName())){
            throw new DuplicateRecordException(DUPLICATE_CATEGORY);
        }
        requestBody.setDeleted(false);
        return serviceCategoryRepository.save(requestBody);
    }

    public ServiceCategoryEntity updateCategory(ServiceCategoryEntity requestBody) {
        return serviceCategoryRepository.save(requestBody);
    }

    @Transactional
    public void deleteCategory(UUID categoryId) {
        if (!serviceCategoryRepository.existsById(categoryId)) {
            throw new BadRequestException("Category not found");
        }
        serviceCategoryRepository.softDelete(categoryId);
    }

    public ServiceCategoryEntity getCategory(UUID categoryId) {
        return serviceCategoryRepository.findByCategoryIdAndDeletedFalse(categoryId)
                .orElseThrow(() -> new BadRequestException("Category not found"));
    }
    public Page<ServiceCategoryEntity> getAllCategories(Pageable pageable) {
        return serviceCategoryRepository.findAllByDeletedFalse(pageable);
    }

    public List<ServiceCategoryEntity> getAllCategoriesByIds(List<UUID> categoryIds) {
        return serviceCategoryRepository.findAllByCategoryIdInAndDeletedFalse(categoryIds);
    }
}
