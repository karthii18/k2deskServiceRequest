package com.ideaux.kdesk.service_request.model;

import lombok.Data;

import java.util.UUID;

@Data
public class NotificationDto {

    private UUID notificationId;
    private String title;
    private String body;
    private boolean isRead;
}
