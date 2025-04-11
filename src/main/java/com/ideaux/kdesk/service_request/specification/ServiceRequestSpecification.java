package com.ideaux.kdesk.service_request.specification;

import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class ServiceRequestSpecification {

    public Specification<ServiceRequestEntity> hasStatus(RequestStatus status) {
        return ((root, query, cb) ->{
            if(status==null)
                return cb.conjunction();

            return  cb.equal(root.get("status"), status);
        } );
    }
}
