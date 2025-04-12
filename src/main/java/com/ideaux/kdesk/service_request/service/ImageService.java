package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.entity.ImageEntity;
import com.ideaux.kdesk.service_request.service.persistence.ImageServicePersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    public final ImageServicePersistence imageServicePersistence;


    public ImageEntity findById(UUID id) {
       return imageServicePersistence.getImageById(id);
    }

}
