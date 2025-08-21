package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.client.NotificationServiceClient;
import com.ideaux.kdesk.service_request.model.NotificationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {


    private final NotificationServiceClient notificationClient;

    public void sendNotification(UUID userId, String title, String Body){
        NotificationRequest request=NotificationRequest.builder()
                .userId(userId)
                .title(title)
                .body(Body)
                .build();
        try{
            notificationClient.sendNotification(request);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
