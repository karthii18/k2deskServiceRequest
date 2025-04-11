package com.ideaux.kdesk.service_request.service.persistence;

import com.ideaux.kdesk.service_request.entity.ImageEntity;
import com.ideaux.kdesk.service_request.exception.RecordNotFoundException;
import com.ideaux.kdesk.service_request.repository.ImageRepository;
import com.ideaux.kdesk.service_request.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.IMAGE_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ImageServicePersistence {
    private final ImageRepository imageRepository;

    public ImageEntity getImageById(UUID imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(()-> new RecordNotFoundException(IMAGE_NOT_FOUND));
    }

}
