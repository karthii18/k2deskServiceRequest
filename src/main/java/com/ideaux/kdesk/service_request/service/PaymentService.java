package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.entity.PaymentDetails;
import com.ideaux.kdesk.service_request.model.MonthlyPaymentSummary;
import com.ideaux.kdesk.service_request.model.MonthlyPaymentSummaryDTO;
import com.ideaux.kdesk.service_request.model.PaymentDto;
import com.ideaux.kdesk.service_request.service.persistence.PaymentPersistence;
import com.ideaux.kdesk.service_request.specification.PaymentSpecification;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentPersistence paymentPersistence;
    private final ModelMapper modelMapper;
    private final PaymentSpecification paymentSpecification;

    public PaymentDto createPaymentDetails(PaymentDto paymentDto){
        PaymentDetails entity=modelMapper.map(paymentDto,PaymentDetails.class);
        return modelMapper.map(paymentPersistence.createPaymentDetails(entity),PaymentDto.class);
    }

    public PaymentDto getById(UUID paymentId){
        return modelMapper.map(paymentPersistence.getPaymentDetailsById(paymentId),PaymentDto.class);
    }

    public List<PaymentDto> getAll(UUID customerId, LocalDateTime fromDate, LocalDateTime toDate){
        Specification<PaymentDetails> spec= Specification
                .where(paymentSpecification.hasCustomerId(customerId))
                .and(paymentSpecification.dateFilter(fromDate,toDate));
        return  paymentPersistence.getAllPaymentDetails(spec)
                .stream()
                .map(entity->modelMapper.map(entity,PaymentDto.class))
                .toList();
    }



    /**
     * Get monthly payment summary for a specific date range
     */
    /**
     * Get monthly payment summary for a specific date range (raw projection)
     */
    public List<MonthlyPaymentSummary> getMonthlyPaymentSummaryRaw(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentPersistence.getMonthlyPaymentSummary(startDate, endDate);
    }

    /**
     * Get monthly payment summary as DTOs for a specific date range
     */
    public List<MonthlyPaymentSummaryDTO> getMonthlyPaymentSummary(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentPersistence.getMonthlyPaymentSummary(startDate, endDate)
                .stream()
                .map(MonthlyPaymentSummaryDTO::fromProjection)
                .collect(Collectors.toList());
    }

    /**
     * Get monthly payment summary for the last N months
     */
    public List<MonthlyPaymentSummaryDTO> getPaymentSummaryForLastMonths(int months) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusMonths(months);
        return getMonthlyPaymentSummary(startDate, endDate);
    }

    /**
     * Get monthly payment summary for a specific year
     */
    public List<MonthlyPaymentSummaryDTO> getPaymentSummaryForYear(int year) {
        LocalDateTime startDate = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(year, 12, 31, 23, 59, 59);
        return getMonthlyPaymentSummary(startDate, endDate);
    }

    /**
     * Get monthly payment summary for current year
     */
    public List<MonthlyPaymentSummaryDTO> getPaymentSummaryForCurrentYear() {
        int currentYear = LocalDateTime.now().getYear();
        return getPaymentSummaryForYear(currentYear);
    }

}
