package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.RequestRejection;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RequestRejectionRepository extends JpaRepository<RequestRejection, UUID> {
    boolean existsByServiceRequestAndProviderId(ServiceRequestEntity request, UUID providerId);
    List<RequestRejection> findByServiceRequest(ServiceRequestEntity request);
}
