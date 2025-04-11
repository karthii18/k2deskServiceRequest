package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import com.ideaux.kdesk.service_request.exception.DuplicateRecordException;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;
import com.ideaux.kdesk.service_request.repository.ServiceCategoryRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.CATEGORY_NOT_FOUND;
import static com.ideaux.kdesk.service_request.constants.ErrorMessage.DUPLICATE_CATEGORY;

@Service
@RequiredArgsConstructor
public class ServiceCategoryPersistence {
 private final ServiceCategoryRepository serviceCategoryRepository;

 public ServiceCategoryEntity createCategory(ServiceCategoryEntity requestBody) {

     if (serviceCategoryRepository.existsByCategoryName(requestBody.getCategoryName())){
         throw new DuplicateRecordException(DUPLICATE_CATEGORY);
     }
     return serviceCategoryRepository.save(requestBody);
 }

 public ServiceCategoryEntity updateCategory(ServiceCategoryEntity requestBody) {
     return serviceCategoryRepository.save(requestBody);
 }

 public void deleteCategory(UUID  categoryId) {
     serviceCategoryRepository.deleteById(categoryId);
 }
 public ServiceCategoryEntity getCategory(UUID categoryId) {
     return serviceCategoryRepository.findById(categoryId)
             .orElseThrow(() -> new RecordNotFoundException(CATEGORY_NOT_FOUND));
 }
 public List<ServiceCategoryEntity> getAllCategories() {
     return serviceCategoryRepository.findAll();
 }

}
