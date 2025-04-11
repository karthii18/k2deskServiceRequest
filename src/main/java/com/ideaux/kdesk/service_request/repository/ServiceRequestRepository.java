package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequestEntity, UUID>,
        JpaSpecificationExecutor<ServiceRequestEntity> {
    List<ServiceRequestEntity> findAllByUserId(UUID userId);

    List<ServiceRequestEntity> findAllByProviderId(UUID providerId);
}