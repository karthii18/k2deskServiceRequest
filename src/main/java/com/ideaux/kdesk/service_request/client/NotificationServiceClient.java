package com.ideaux.kdesk.service_request.client;


import com.ideaux.kdesk.service_request.model.NotificationDto;
import com.ideaux.kdesk.service_request.model.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification")
//@FeignClient(name = "notification",url = "https://kdeskinnovations.in/notification")
public interface NotificationServiceClient {

    @PostMapping("/notification/send")
    public ResponseEntity<NotificationDto> sendNotification(NotificationRequest request);
}
