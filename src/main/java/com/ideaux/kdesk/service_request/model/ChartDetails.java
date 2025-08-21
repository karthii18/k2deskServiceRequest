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
public class ChartDetails {

    private int month;
    private long bookingCount;
    private BigDecimal income;
}
