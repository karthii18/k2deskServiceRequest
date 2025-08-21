package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.PaymentDetails;
import com.ideaux.kdesk.service_request.model.MonthlyPaymentSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentDetails,
        UUID>, JpaSpecificationExecutor<PaymentDetails> {

    @Query(value = "SELECT " +
            "EXTRACT(YEAR FROM created_on) AS year, " +
            "EXTRACT(MONTH FROM created_on) AS month, " +
            "SUM(amount) AS totalAmount, " +
            "COUNT(*) AS totalPayments, " +
            "SUM(CASE WHEN status = 'success' THEN 1 ELSE 0 END) AS successfulPayments, " +
            "SUM(CASE WHEN status = 'failed' THEN 1 ELSE 0 END) AS failedPayments " +
            "FROM payment_details " +
            "WHERE created_on BETWEEN :startDate AND :endDate " +
            "GROUP BY EXTRACT(YEAR FROM created_on), EXTRACT(MONTH FROM created_on) " +
            "ORDER BY year DESC, month DESC", nativeQuery = true)
    List<MonthlyPaymentSummary> getMonthlyPaymentSummary(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentDetails p " +
            "WHERE p.createdAt BETWEEN :startDateTime AND :endDateTime " +
            "AND p.status = 'SUCCESS'")
    BigDecimal sumTotalAmountOfSuccessfulPayments(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime);


//    @Query(value = "SELECT MONTH(p.created_at) AS month, COALESCE(SUM(p.amount), 0) AS income " +
//            "FROM payment_details p " +
//            "WHERE YEAR(p.created_at) = :year " +
//            "AND p.status = 'SUCCESS' " +
//            "GROUP BY MONTH(p.created_at) " +
//            "ORDER BY MONTH(p.created_at)", nativeQuery = true)
//    List<Object[]> getMonthlyIncomeByYear(@Param("year") int year);


    @Query(value = "SELECT EXTRACT(MONTH FROM p.created_at) AS month, COALESCE(SUM(p.amount), 0) AS income " +
            "FROM payment_details p " +
            "WHERE EXTRACT(YEAR FROM p.created_at) = :year " +
            "AND p.status = 'SUCCESS' " +
            "GROUP BY EXTRACT(MONTH FROM p.created_at) " +
            "ORDER BY EXTRACT(MONTH FROM p.created_at)", nativeQuery = true)
    List<Object[]> getMonthlyIncomeByYear(@Param("year") int year);


}
