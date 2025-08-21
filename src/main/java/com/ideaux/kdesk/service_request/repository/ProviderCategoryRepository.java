package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.ProviderCategory;

import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProviderCategoryRepository extends JpaRepository<ProviderCategory, UUID> {
    // You can add custom query methods here if needed
    List<ProviderCategory> findByProviderId(UUID providerId);

    // Find provider categories that contain a specific zip code
    @Query("SELECT pc FROM ProviderCategory pc JOIN pc.zipCodes zc WHERE zc = :zipCode")
    List<ProviderCategory> findByZipCode(@Param("zipCode") String zipCode);

//    List<ProviderCategory> findByServiceCategory(ServiceCategoryEntity serviceCategory);

    List<ProviderCategory> findByServiceCategoryId(UUID categoryId);
}