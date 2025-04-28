package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.PaymentDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentDetails,
        UUID>, JpaSpecificationExecutor<PaymentDetails> {
}
