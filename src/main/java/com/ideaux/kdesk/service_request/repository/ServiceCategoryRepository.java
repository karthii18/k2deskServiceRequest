package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategoryEntity, UUID>,
        JpaSpecificationExecutor<ServiceCategoryEntity> {
    boolean existsByCategoryName(@NotBlank(message = "Category Name Cannot be Empty") String categoryName);

    Optional<ServiceCategoryEntity> findByCategoryIdAndDeletedFalse(UUID id);

    Page<ServiceCategoryEntity> findAllByDeletedFalse(Pageable pageable);

    List<ServiceCategoryEntity> findAllByCategoryIdInAndDeletedFalse(List<UUID> categoryIds);

    boolean existsByCategoryNameAndDeletedFalse(String categoryName);

    @Modifying
    @Query("UPDATE ServiceCategoryEntity sc SET sc.deleted = true WHERE sc.categoryId = :categoryId")
    void softDelete(@Param("categoryId") UUID categoryId);
}