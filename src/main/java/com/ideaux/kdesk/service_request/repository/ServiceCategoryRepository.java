package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategoryEntity, UUID>,
        JpaSpecificationExecutor<ServiceCategoryEntity> {
    boolean existsByCategoryName(@NotBlank(message = "Category Name Cannot be Empty") String categoryName);
}