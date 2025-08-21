package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequestEntity, UUID>,
        JpaSpecificationExecutor<ServiceRequestEntity> {
    List<ServiceRequestEntity> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    List<ServiceRequestEntity> findAllByProviderId(UUID providerId);

    List<ServiceRequestEntity> findByStatusOrderByRequestDateDesc(RequestStatus requestStatus);

    List<ServiceRequestEntity> findByProviderIdAndStatusOrderByRequestDateDesc(UUID providerId, RequestStatus status);

    @Query("SELECT COUNT(sr) FROM ServiceRequestEntity sr " +
            "WHERE sr.requestDate BETWEEN :startDateTime AND :endDateTime ")
    Long countTotalActiveServiceRequestBetweenDates(
            @Param("startDateTime") LocalDate startDateTime,
            @Param("endDateTime") LocalDate endDateTime);

//    @Query(value = "SELECT MONTH(sr.request_date) AS month, COUNT(*) AS count " +
//            "FROM service_request_entity sr " +
//            "WHERE YEAR(sr.request_date) = :year " +
//            "GROUP BY MONTH(sr.request_date) " +
//            "ORDER BY MONTH(sr.request_date)", nativeQuery = true)
//    List<Object[]> countMonthlyServiceRequests(@Param("year") int year);

    @Query(
            value = "SELECT EXTRACT(MONTH FROM sr.request_date) AS month, COUNT(*) AS count " +
                    "FROM service_request_entity sr " +
                    "WHERE EXTRACT(YEAR FROM sr.request_date) = :year " +
                    "GROUP BY EXTRACT(MONTH FROM sr.request_date) " +
                    "ORDER BY EXTRACT(MONTH FROM sr.request_date)",
            nativeQuery = true
    )
    List<Object[]> countMonthlyServiceRequests(@Param("year") int year);


    int countByStatusAndProviderId(RequestStatus requestStatus, UUID providerId);

    Page<ServiceRequestEntity> findAllByUserId(UUID userId, Pageable pageable);

    List<ServiceRequestEntity> findByProviderIdAndStatus(UUID providerId, RequestStatus status);

    @Query("SELECT u FROM ServiceRequestEntity u WHERE u.status = :status AND u.requestDate <= :cutoffTime")
    List<ServiceRequestEntity> findTasksNotCompletedWithin24Hours(RequestStatus status,LocalDate cutoffTime);

    @Query("SELECT u FROM ServiceRequestEntity u WHERE u.status = :status AND u.requestDate <= :cutoffTime")
    List<ServiceRequestEntity> findTasksNotPaidWithin1Week(RequestStatus status,LocalDate cutoffTime);




}