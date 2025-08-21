package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.model.DashboardDetails;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import com.ideaux.kdesk.service_request.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.SERVICE_REQUEST_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ServiceRequestPersistence {
    private final ServiceRequestRepository serviceRequestRepository;


    public ServiceRequestEntity save(ServiceRequestEntity entity) {

        return serviceRequestRepository.save(entity);
    }

    public ServiceRequestEntity findById(UUID id) {
        return serviceRequestRepository.findById(id)
                .orElseThrow(()->new RecordNotFoundException(SERVICE_REQUEST_NOT_FOUND));
    }

    public Page<ServiceRequestEntity> findAll(Pageable pageable) {
        return serviceRequestRepository.findAll(pageable);
    }

    public Page<ServiceRequestEntity> findAllByUserId(UUID userId,Pageable pageable) {
        return serviceRequestRepository.findAllByUserId(userId,pageable);
    }
    public List<ServiceRequestEntity> findAllByProvider(UUID providerId) {
        return serviceRequestRepository.findAllByProviderId(providerId);
    }

    public ServiceRequestEntity updateRequest(ServiceRequestEntity entity) {
        return serviceRequestRepository.save(entity);
    }

    public List<ServiceRequestEntity> findByStatusOrderByRequestDateDesc(RequestStatus requestStatus) {
        return serviceRequestRepository.findByStatusOrderByRequestDateDesc(requestStatus);
    }

    public List<ServiceRequestEntity> findAllByProviderAndStatus(UUID providerId, RequestStatus status) {
        return serviceRequestRepository.findByProviderIdAndStatus(providerId,status);
    }

    public DashboardDetails getServiceRequestStatisticsCount(String timeDuration) {
        Map<String, LocalDateTime[]> dateRanges = calculateDateRange(timeDuration);
        LocalDateTime[] currentRange = dateRanges.get("CURRENT");
        LocalDateTime[] previousRange = dateRanges.get("PREVIOUS");
        Long currentUsers = serviceRequestRepository.countTotalActiveServiceRequestBetweenDates(currentRange[0].toLocalDate(), currentRange[1].toLocalDate());
        Long previousUsers = serviceRequestRepository.countTotalActiveServiceRequestBetweenDates(previousRange[0].toLocalDate(), previousRange[1].toLocalDate());
        String change = calculatePercentageChange(previousUsers, currentUsers);
        DashboardDetails activeService =new DashboardDetails();
        activeService.setBookingCount(currentUsers);
        activeService.setChangesInBookingCountPercentage(change);
        return activeService;
    }


    private String calculatePercentageChange(long previous, long current) {
        if (previous == 0) {
            return current == 0 ? "0%" : "100%";
        }
        double change = ((double) (current - previous) / previous) * 100;
        return String.format("%.2f%%", change);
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

    public int countByStatusAndProviderId(RequestStatus requestStatus, UUID providerId) {
        return serviceRequestRepository.countByStatusAndProviderId(requestStatus, providerId);
    }


}
