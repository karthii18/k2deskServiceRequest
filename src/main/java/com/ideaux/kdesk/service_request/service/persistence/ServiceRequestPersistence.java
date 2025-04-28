package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import com.ideaux.kdesk.service_request.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.SERVICE_REQUEST_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ServiceRequestPersistence {
    private final ServiceRequestRepository serviceRequestRepository;


    public ServiceRequestEntity save(ServiceRequestEntity entity) {

        return serviceRequestRepository.save(entity);
    }

    public ServiceRequestEntity findById(UUID id) {
        return serviceRequestRepository.findById(id)
                .orElseThrow(()->new RecordNotFoundException(SERVICE_REQUEST_NOT_FOUND));
    }

    public List<ServiceRequestEntity> findAll() {
        return serviceRequestRepository.findAll();
    }

    public List<ServiceRequestEntity> findAllByUserId(UUID userId) {
        return serviceRequestRepository.findAllByUserId(userId);
    }
    public List<ServiceRequestEntity> findAllByProvider(UUID providerId) {
        return serviceRequestRepository.findAllByProviderId(providerId);
    }

    public ServiceRequestEntity updateRequest(ServiceRequestEntity entity) {
        return serviceRequestRepository.save(entity);
    }
}
