package com.ideaux.kdesk.service_request.repository;

import com.ideaux.kdesk.service_request.entity.ImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface ImageRepository extends JpaRepository<ImageEntity, UUID>,
        JpaSpecificationExecutor<ImageEntity> {
}