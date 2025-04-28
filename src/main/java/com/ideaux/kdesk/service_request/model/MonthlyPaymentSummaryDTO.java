package com.ideaux.kdesk.service_request.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyPaymentSummaryDTO {
    private Integer year;
    private Integer month;
    private String monthName;
    private Double totalAmount;
    private Long totalPayments;
    private Long successfulPayments;
    private Long failedPayments;
    private Double successRate;

    /**
     * Factory method to create a DTO from the projection
     */
    public static MonthlyPaymentSummaryDTO fromProjection(MonthlyPaymentSummary summary) {
        MonthlyPaymentSummaryDTO dto = new MonthlyPaymentSummaryDTO();
        dto.setYear(summary.getYear());
        dto.setMonth(summary.getMonth());
        dto.setMonthName(Month.of(summary.getMonth()).getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        dto.setTotalAmount(summary.getTotalAmount());
        dto.setTotalPayments(summary.getTotalPayments());
        dto.setSuccessfulPayments(summary.getSuccessfulPayments());
        dto.setFailedPayments(summary.getFailedPayments());

        // Calculate success rate
        if (summary.getTotalPayments() > 0) {
            dto.setSuccessRate((double) summary.getSuccessfulPayments() / summary.getTotalPayments() * 100);
        } else {
            dto.setSuccessRate(0.0);
        }

        return dto;
    }
}

