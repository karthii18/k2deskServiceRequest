package com.ideaux.kdesk.service_request.model;

public interface MonthlyPaymentSummary {
    Integer getYear();
    Integer getMonth();
    Double getTotalAmount();
    Long getTotalPayments();
    Long getSuccessfulPayments();
    Long getFailedPayments();
}
