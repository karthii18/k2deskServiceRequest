package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.entity.TermsAndConditions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TermsAndConditionsRepository extends JpaRepository<TermsAndConditions, UUID>{


}
