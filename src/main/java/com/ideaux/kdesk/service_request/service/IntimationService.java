package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.client.UserServiceClient;
import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.model.UserEntity;
import com.ideaux.kdesk.service_request.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class IntimationService {

    private final ServiceRequestRepository serviceRequestRepository;

    private final UserServiceClient userServiceClient;

    private final SmsService smsService;

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void sendReminderForUncompletedTasks() {
        LocalDate cutoffTime = LocalDate.now().minusDays(1);
        List<ServiceRequestEntity> overdueTasks = serviceRequestRepository.findTasksNotCompletedWithin24Hours(RequestStatus.InProgress,cutoffTime);
        List<UUID> userIds = overdueTasks.stream()
                .map(ServiceRequestEntity::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
       List<UserEntity> userEntity=userServiceClient.getLatestUserIntimation(userIds).getBody();
        if(!userEntity.isEmpty()) {
            for (UserEntity task : userEntity) {
                boolean sent = smsService.sendIntimation(task.getPhoneNumber());
                if (sent) {
                    log.info("Reminder SMS sent to {}", task.getPhoneNumber());
                } else {
                    log.warn("Failed to send reminder to {}", task.getPhoneNumber());
                }
            }
        }
    }


    @Scheduled(fixedRate = 7 * 24 * 60 * 60 * 1000)
    public void sendReminderForProviderCommissionNotToPay() {
        LocalDate cutoffTime = LocalDate.now().minusWeeks(1);
        List<ServiceRequestEntity> overdueTasks = serviceRequestRepository.findTasksNotPaidWithin1Week(RequestStatus.Completed,cutoffTime);
        List<UUID> providerIds = overdueTasks.stream()
                .map(ServiceRequestEntity::getProviderId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<UserEntity> userEntity=userServiceClient.getLatestUserIntimation(providerIds).getBody();
        if(!userEntity.isEmpty()) {
            for (UserEntity task : userEntity) {
                boolean sent = smsService.sendIntimationToProvider(task.getPhoneNumber());
                if (sent) {
                    log.info("Reminder SMS sent to {}", task.getPhoneNumber());
                } else {
                    log.warn("Failed to send reminder to {}", task.getPhoneNumber());
                }
            }
        }
    }


}
