package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.entity.PaymentDetails;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.model.MonthlyPaymentSummary;
import com.ideaux.kdesk.service_request.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.context.named.NamedContextFactory;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.PAYMENT_DETAILS_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class PaymentPersistence {
  private PaymentRepository paymentRepository;

  public PaymentDetails createPaymentDetails(PaymentDetails details){
       return paymentRepository.save(details);
  }
  public PaymentDetails getPaymentDetailsById(UUID paymentId){
      return paymentRepository.findById(paymentId)
              .orElseThrow(()->new RecordNotFoundException(PAYMENT_DETAILS_NOT_FOUND));
  }

  public List<PaymentDetails> getAllPaymentDetails(Specification<PaymentDetails> specification){
      return paymentRepository.findAll(specification);

  }


    public List<MonthlyPaymentSummary> getMonthlyPaymentSummary(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRepository.getMonthlyPaymentSummary(startDate, endDate);
    }
}
