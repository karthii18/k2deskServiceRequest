package com.ideaux.kdesk.service_request.controller;

import com.ideaux.kdesk.service_request.entity.PaymentTransaction;
import com.ideaux.kdesk.service_request.model.*;
import com.ideaux.kdesk.service_request.service.PaymentService;
import com.razorpay.RazorpayException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Create a paymentRecord", description = "Create a paymentRecord")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Created Successfully", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto create(
            @RequestBody @Valid PaymentDto requestBody
    ){
        return paymentService.createPaymentDetails(requestBody);
    }

    @Operation(summary = "get a paymentRecord", description = "Get a paymentRecord")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/{paymentId}")
    @ResponseStatus(HttpStatus.OK)
    public PaymentDto getARecord(@PathVariable("paymentId")UUID paymentId)
    {
        return paymentService.getById(paymentId);
    }

    @Operation(summary = "get all paymentRecord", description = "Get all paymentRecord")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<PaymentDto> getARecord(
            @RequestParam(required = false)UUID customerId,
            @RequestParam(required = false)LocalDateTime fromDate,
            @RequestParam(required = false)LocalDateTime toDate
            )
    {
        return paymentService.getAll(customerId,fromDate,toDate);
    }

//for Dashboard
@GetMapping("/summary/monthly")
public ResponseEntity<List<MonthlyPaymentSummaryDTO>> getMonthlyPaymentSummary(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
    return ResponseEntity.ok(paymentService.getMonthlyPaymentSummary(startDate, endDate));
}

    @GetMapping("/summary/last-months/{months}")
    public ResponseEntity<List<MonthlyPaymentSummaryDTO>> getPaymentSummaryForLastMonths(@PathVariable int months) {
        return ResponseEntity.ok(paymentService.getPaymentSummaryForLastMonths(months));
    }

    @GetMapping("/summary/year/{year}")
    public ResponseEntity<List<MonthlyPaymentSummaryDTO>> getPaymentSummaryForYear(@PathVariable int year) {
        return ResponseEntity.ok(paymentService.getPaymentSummaryForYear(year));
    }

    @GetMapping("/summary/current-year")
    public ResponseEntity<List<MonthlyPaymentSummaryDTO>> getPaymentSummaryForCurrentYear() {
        return ResponseEntity.ok(paymentService.getPaymentSummaryForCurrentYear());
    }

    @GetMapping("/dashboard/details")
    public ResponseEntity<DashboardDetails> getDashboardSummaries(
            @RequestParam(defaultValue = "MONTHLY") String timeDuration
    ) {
        return ResponseEntity.ok(paymentService.getDashboardDetails(timeDuration));
    }

//    @GetMapping("/dashboard/details")
//    public ResponseEntity<DashboardDetails> getDashboardSummaries(
//            @RequestParam(required = false) String timeDuration
//    ) {
//        if (timeDuration == null || timeDuration.isBlank()) {
//            timeDuration = "MONTH";
//        }
//        return ResponseEntity.ok(paymentService.getDashboardDetails(timeDuration));
//    }

    @Operation(summary = "get a paymentRecord", description = "Get a paymentRecord")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
    })
    @GetMapping("/dashboard/line-chart")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<ChartDetails>> getMonthlyWiseData(
            @RequestParam(required = false) int year) {
        return ResponseEntity.ok(paymentService.getMonthlyWiseBookingDetails(year));
    }

    @PostMapping("/capture/{paymentId}")
    public ResponseEntity<String> capturePayment(@PathVariable String paymentId,@RequestParam double amount) {
        try {
            String response = paymentService.capturePayment(paymentId, amount);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/payment_details")
    public ResponseEntity<PaymentTransaction> savePayment(@RequestBody PaymentTransaction paymentTransaction) {
        PaymentTransaction savedTransaction = paymentService.save(paymentTransaction);
        return ResponseEntity.ok(savedTransaction);
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<Page<PaymentTransactionDto>> getByProviderId(
            @PathVariable UUID providerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PaymentTransactionDto> transactions = paymentService.getAllByProviderId(providerId, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<PaymentTransactionDto>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PaymentTransactionDto> transactions = paymentService.getAllPayment(pageable);
        return ResponseEntity.ok(transactions);
    }

}
