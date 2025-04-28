package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ProviderCategory;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.exception.BadRequestException;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import com.ideaux.kdesk.service_request.service.persistence.ProviderCategoryPersistence;
import com.ideaux.kdesk.service_request.service.persistence.ServiceRequestPersistence;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.SERVICE_REQUEST_ALREADY_ACCEPTED;
import static com.ideaux.kdesk.service_request.constants.ErrorMessage.SERVICE_REQUEST_ALREADY_CANCELED;
import static com.ideaux.kdesk.service_request.constants.NotificationConstants.NEW_REQUEST;
import static com.ideaux.kdesk.service_request.constants.NotificationConstants.RAISED_REQUEST;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {
    private final ModelMapper modelMapper;
    private final ServiceRequestPersistence serviceRequestPersistence;
    private final ProviderCategoryPersistence providerCategoryPersistence;
    private final NotificationService notificationService;

    @Transactional
    public ServiceRequestDto create(ServiceRequestDto serviceRequestDto) {


        serviceRequestDto.setStatus(RequestStatus.Requested);
        ServiceRequestEntity result=serviceRequestPersistence
                .save(modelMapper.map(serviceRequestDto, ServiceRequestEntity.class));


       List<ProviderCategory> list=providerCategoryPersistence.findByServiceCategory(result.getServiceCategory());
        list.forEach(provider->{
            notificationService.sendNotification(
                    provider.getProviderId(),
                    NEW_REQUEST,
                    String.format(RAISED_REQUEST,provider.getServiceCategory().getCategoryName()));
        });
        return modelMapper.map(result,ServiceRequestDto.class);

    }
    public ServiceRequestDto findById(UUID id) {
        return modelMapper.map(serviceRequestPersistence.findById(id),ServiceRequestDto.class);
    }
    public List<ServiceRequestDto> findAll() {
        return serviceRequestPersistence.findAll()
                .stream()
                .map(serviceRequestDto -> modelMapper.map(serviceRequestDto, ServiceRequestDto.class))
                .collect(Collectors.toList());
    }

    public ServiceRequestDto update(ServiceRequestDto serviceRequestDto) {
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(modelMapper.map(serviceRequestDto, ServiceRequestEntity.class))
                ,ServiceRequestDto.class);
    }

    public ServiceRequestDto acceptRequest(UUID requestId, UUID providerId ) {
       ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);
       if(request.getStatus()==RequestStatus.Accepted){
           throw new BadRequestException(SERVICE_REQUEST_ALREADY_ACCEPTED);
       }
        request.setStatus(RequestStatus.Accepted);
       request.setProviderId(providerId);
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(request)
                ,ServiceRequestDto.class);
    }

    public ServiceRequestDto updateStatus(UUID requestId, RequestStatus status) {
        if (status != RequestStatus.Pending &&
                status != RequestStatus.InProgress &&
                status != RequestStatus.Completed) {
            throw new BadRequestException("Status must be Pending, InProgress, or Completed");
        }
        ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);
        request.setStatus(status);
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(request)
                ,ServiceRequestDto.class);
    }
    public ServiceRequestDto CancelRequest(UUID requestId, UUID userId) {
        ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);

        if (request.getStatus()==RequestStatus.Canceled) {
               throw new BadRequestException(SERVICE_REQUEST_ALREADY_CANCELED);
        }

        request.setStatus(RequestStatus.Canceled);
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(request)
                ,ServiceRequestDto.class);
    }

    public List<ServiceRequestDto> findByUser(UUID userId) {
       return serviceRequestPersistence.findAllByUserId(userId)
               .stream().map(entity->modelMapper.map(entity,ServiceRequestDto.class))
               .toList();
    }

    public List<ServiceRequestDto> findByProvider(UUID providerId) {
        return serviceRequestPersistence.findAllByProvider(providerId)
                .stream().map(entity->modelMapper.map(entity,ServiceRequestDto.class))
                .toList();
    }
}
