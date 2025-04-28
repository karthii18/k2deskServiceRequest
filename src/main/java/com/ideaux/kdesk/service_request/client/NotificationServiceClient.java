package com.ideaux.kdesk.service_request.client;


import com.ideaux.kdesk.service_request.model.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "NOTIFICATION", path="/notification")
public interface NotificationServiceClient {

    @PostMapping("/create")
    NotificationRequest createNotification(NotificationRequest request);
}
