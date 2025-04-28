package com.ideaux.kdesk.service_request.specification;

import com.ideaux.kdesk.service_request.entity.PaymentDetails;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;
@Component
public class PaymentSpecification {

    public Specification<PaymentDetails> hasCustomerId(UUID customerId) {
        return ((root, query, criteriaBuilder) -> {
            if(customerId==null)
                return criteriaBuilder.conjunction();
            return  criteriaBuilder.equal(root.get("customerId"),customerId);
        });
    }

    public Specification<PaymentDetails> dateFilter(LocalDateTime fromDate, LocalDateTime toDate) {
        return ((root, query, criteriaBuilder) -> {
            if(fromDate == null && toDate == null)
                return criteriaBuilder.conjunction();

            LocalDateTime effectiveToDate = toDate;
            if(fromDate != null && toDate == null)
                effectiveToDate = LocalDateTime.now();

            return criteriaBuilder.between(root.get("createdAt"), fromDate, effectiveToDate);
        });
    }
}
