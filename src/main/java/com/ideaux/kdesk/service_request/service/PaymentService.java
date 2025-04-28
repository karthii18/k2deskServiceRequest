package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.entity.PaymentDetails;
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

}
