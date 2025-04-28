package com.ideaux.kdesk.service_request.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private UUID paymentId;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private String razorpaySignature;
    private double amount;
    private String currency;
    private String status;
    private String paymentMethod;
    private String description;
    private String email;
    private String contact;
    private String customerId;
    private String errorCode;
    private String errorDescription;
    private String bankTransactionId;
    private ServiceRequestDto request;
}
