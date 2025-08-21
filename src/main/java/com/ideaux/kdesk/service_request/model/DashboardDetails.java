package com.ideaux.kdesk.service_request.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDetails {

    private Long usersCount;
    private String changesInUserCountPercentage;
    private Long providersCount;
    private String changesInProvidersCountPercentage;
    private Long bookingCount;
    private String changesInBookingCountPercentage;
    private BigDecimal totalRevenue;
    private String changesInTotalRevenuePercentage;
}
