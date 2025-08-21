package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.client.UserServiceClient;
import com.ideaux.kdesk.service_request.entity.PaymentDetails;
import com.ideaux.kdesk.service_request.entity.PaymentTransaction;
import com.ideaux.kdesk.service_request.entity.ServiceCategoryEntity;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.model.*;
import com.ideaux.kdesk.service_request.repository.PaymentRepository;
import com.ideaux.kdesk.service_request.repository.PaymentTransactionRepository;
import com.ideaux.kdesk.service_request.repository.ServiceRequestRepository;
import com.ideaux.kdesk.service_request.service.persistence.PaymentPersistence;
import com.ideaux.kdesk.service_request.service.persistence.ServiceRequestPersistence;
import com.ideaux.kdesk.service_request.specification.PaymentSpecification;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentPersistence paymentPersistence;
    private final ModelMapper modelMapper;
    private final PaymentSpecification paymentSpecification;
    private final UserServiceClient userServiceClient;
    private final ServiceRequestPersistence serviceRequestPersistence;
//    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final RazorpayClient razorpayClient;
    private final PaymentTransactionRepository paymentTransactionRepository;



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

    public DashboardDetails getDashboardDetails(String timeDuration) {
        DashboardDetails userData = userServiceClient.getUserStatisticsCount(timeDuration).getBody();
        DashboardDetails requested=serviceRequestPersistence.getServiceRequestStatisticsCount(timeDuration);
        userData.setBookingCount(requested.getBookingCount());
        userData.setChangesInBookingCountPercentage(requested.getChangesInBookingCountPercentage());
        DashboardDetails payment=this.getpaymentStatisticsCount(timeDuration);
        userData.setTotalRevenue(payment.getTotalRevenue());
        userData.setChangesInTotalRevenuePercentage(payment.getChangesInTotalRevenuePercentage());
        return userData;
    }

    private DashboardDetails getpaymentStatisticsCount(String timeDuration) {
        Map<String, LocalDateTime[]> dateRanges = calculateDateRange(timeDuration);
        LocalDateTime[] currentRange = dateRanges.get("CURRENT");
        LocalDateTime[] previousRange = dateRanges.get("PREVIOUS");
        BigDecimal paymentCurrentRequest = paymentRepository.sumTotalAmountOfSuccessfulPayments(currentRange[0], currentRange[1]);
        BigDecimal paymentPreviousRequest = paymentRepository.sumTotalAmountOfSuccessfulPayments(previousRange[0], previousRange[1]);
        String change = calculatePercentageChange(paymentPreviousRequest, paymentCurrentRequest);
        DashboardDetails activeService =new DashboardDetails();
        activeService.setTotalRevenue(paymentCurrentRequest);
        activeService.setChangesInTotalRevenuePercentage(change);
        return activeService;
    }

    private String calculatePercentageChange(BigDecimal previous, BigDecimal current) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return (current == null || current.compareTo(BigDecimal.ZERO) == 0) ? "0%" : "100%";
        }

        BigDecimal change = current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return change.setScale(2, RoundingMode.HALF_UP) + "%";
    }



    public Map<String, LocalDateTime[]> calculateDateRange(String timeDuration) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, LocalDateTime[]> dateRanges = new HashMap<>();

        LocalDateTime currentStart = null;
        LocalDateTime currentEnd = null;
        LocalDateTime previousStart = null;
        LocalDateTime previousEnd = null;

        if (timeDuration != null) {
            switch (timeDuration.toUpperCase()) {
                case "DAILY":
                    currentStart = now.toLocalDate().atStartOfDay();
                    currentEnd = now.toLocalDate().atTime(23, 59, 59);

                    previousStart = currentStart.minusDays(1);
                    previousEnd = currentEnd.minusDays(1);
                    break;

                case "WEEKLY":
                    currentStart = now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
                    currentEnd = now.toLocalDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).atTime(23, 59, 59);

                    previousStart = currentStart.minusWeeks(1);
                    previousEnd = currentEnd.minusWeeks(1);
                    break;

                case "MONTHLY":
                    currentStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
                    currentEnd = now.toLocalDate().with(TemporalAdjusters.lastDayOfMonth()).atTime(23, 59, 59);

                    LocalDate previousMonthDate = now.toLocalDate().minusMonths(1);
                    previousStart = previousMonthDate.withDayOfMonth(1).atStartOfDay();
                    previousEnd = previousMonthDate.with(TemporalAdjusters.lastDayOfMonth()).atTime(23, 59, 59);
                    break;

                case "YEARLY":
                    currentStart = now.withDayOfYear(1).toLocalDate().atStartOfDay();
                    currentEnd = now.toLocalDate().with(TemporalAdjusters.lastDayOfYear()).atTime(23, 59, 59);

                    LocalDate previousYear = now.toLocalDate().minusYears(1);
                    previousStart = previousYear.withDayOfYear(1).atStartOfDay();
                    previousEnd = previousYear.with(TemporalAdjusters.lastDayOfYear()).atTime(23, 59, 59);
                    break;

                default:
                    break;
            }
        }

        dateRanges.put("CURRENT", new LocalDateTime[]{currentStart, currentEnd});
        dateRanges.put("PREVIOUS", new LocalDateTime[]{previousStart, previousEnd});
        return dateRanges;
    }

    public List<ChartDetails> getMonthlyWiseBookingDetails(int year) {
        List<Object[]> bookingData = serviceRequestRepository.countMonthlyServiceRequests(year);
        List<Object[]> incomeData = paymentRepository.getMonthlyIncomeByYear(year);

        Map<Integer, ChartDetails> chartDataMap = new HashMap<>();

        // Initialize all 12 months with default data
        for (int month = 1; month <= 12; month++) {
            chartDataMap.put(month, new ChartDetails(month, 0L, BigDecimal.ZERO));
        }

        // Populate booking counts
        for (Object[] row : bookingData) {
            int month = ((Number) row[0]).intValue();
            long count = ((Number) row[1]).longValue();
            chartDataMap.get(month).setBookingCount(count);
        }

        // Populate incomes
        for (Object[] row : incomeData) {
            int month = ((Number) row[0]).intValue();
            BigDecimal income = (BigDecimal) row[1];
            chartDataMap.get(month).setIncome(income);
        }

        return chartDataMap.values().stream()
                .sorted(Comparator.comparingInt(ChartDetails::getMonth))
                .collect(Collectors.toList());
    }


    public String capturePayment(String paymentId, double amount) throws RazorpayException {
        JSONObject captureRequest = new JSONObject();
        captureRequest.put("amount", amount);
        JSONObject capturedPayment = razorpayClient.payments.capture(paymentId, captureRequest).toJson();
        return capturedPayment.toString();
    }

    public PaymentTransaction save(PaymentTransaction paymentTransaction) {
        paymentTransaction.setDate(LocalDate.now().toString());
        return paymentTransactionRepository.save(paymentTransaction);

    }

//    public Page<PaymentTransactionDto> getAllByProviderId(UUID providerId, Pageable pageable) {
//        return paymentTransactionRepository.findAllByProviderId(providerId, pageable)
//                .map(entity -> {
//                    PaymentTransactionDto dto = modelMapper.map(entity, PaymentTransactionDto.class);
//                    dto.setUserInfo(userServiceClient.getUserById(dto.getUserId()));
//                    dto.setProviderInfo(userServiceClient.getUserById(dto.getProviderId()));
//                    return dto;
//                });
//    }

    public Page<PaymentTransactionDto> getAllByProviderId(UUID providerId, Pageable pageable) {
        return paymentTransactionRepository.findAllByProviderId(providerId, pageable)
                .map(entity -> {
                    PaymentTransactionDto dto = modelMapper.map(entity, PaymentTransactionDto.class);

                    dto.setUserInfo(userServiceClient.getUserById(dto.getUserId()));
                    dto.setProviderInfo(userServiceClient.getUserById(dto.getProviderId()));

                    if (entity.getRequestId() != null) {
                        serviceRequestRepository.findById(entity.getRequestId()).ifPresent(request -> {
                            if (request.getServiceCategory() != null) {
                                ServiceCategoryEntity category = request.getServiceCategory();
                                dto.setCommission(category.getCommission());
                                dto.setTotalValue(category.getTotalValue());
                                dto.setGst(category.getGst());
                            }
                        });
                    }

                    return dto;
                });
    }

    public Page<PaymentTransactionDto> getAllPayment(Pageable pageable) {
            return paymentTransactionRepository.findAll(pageable)
                    .map(entity -> {
                        PaymentTransactionDto dto = modelMapper.map(entity, PaymentTransactionDto.class);
                        dto.setUserInfo(userServiceClient.getUserById(dto.getUserId()));
                        dto.setProviderInfo(userServiceClient.getUserById(dto.getProviderId()));
                        return dto;
                    });
    }
}
