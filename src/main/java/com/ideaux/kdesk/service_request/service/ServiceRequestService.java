package com.ideaux.kdesk.service_request.service;

import com.ideaux.kdesk.service_request.client.UserServiceClient;
import com.ideaux.kdesk.service_request.customData.RequestStatus;
import com.ideaux.kdesk.service_request.entity.ProviderCategory;
import com.ideaux.kdesk.service_request.entity.RequestRejection;
import com.ideaux.kdesk.service_request.entity.ServiceRequestEntity;
import com.ideaux.kdesk.service_request.entity.TermsAndConditions;
import com.ideaux.kdesk.service_request.exception.BadRequestException;
import com.ideaux.kdesk.service_request.model.CountList;
import com.ideaux.kdesk.service_request.model.ReviewDto;
import com.ideaux.kdesk.service_request.model.ServiceRequestDto;
import com.ideaux.kdesk.service_request.model.UserDto;
import com.ideaux.kdesk.service_request.repository.RequestRejectionRepository;
import com.ideaux.kdesk.service_request.repository.TermsAndConditionsRepository;
import com.ideaux.kdesk.service_request.service.persistence.ProviderCategoryPersistence;
import com.ideaux.kdesk.service_request.service.persistence.ServiceRequestPersistence;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static com.ideaux.kdesk.service_request.constants.ErrorMessage.*;
import static com.ideaux.kdesk.service_request.constants.ErrorMessage.INVALID_USER_TO_CANCEL;
import static com.ideaux.kdesk.service_request.constants.ErrorMessage.REQUEST_ALREADY_ACCEPTED;
import static com.ideaux.kdesk.service_request.constants.NotificationConstants.*;
import com.ideaux.kdesk.service_request.model.ServiceCategoryDto;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {
    private final ModelMapper modelMapper;
    private final ServiceRequestPersistence serviceRequestPersistence;
    private final ProviderCategoryPersistence providerCategoryPersistence;
    private final NotificationService notificationService;
    private final UserServiceClient userServiceClient;
    private final ServiceCategoryService serviceCategoryService;
    private final TermsAndConditionsRepository termsAndConditionsRepository;
    private final RequestRejectionRepository requestRejectionRepository;

    private final Map<String, double[]> pinCodeCache = new ConcurrentHashMap<>();

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ServiceRequestService.class);

    private final RestTemplate restTemplate = new RestTemplate();


    @Transactional
    public ServiceRequestDto create(ServiceRequestDto serviceRequestDto) {

        serviceRequestDto.setStatus(RequestStatus.Requested);
        ServiceRequestEntity result=null;
        try {
            result = serviceRequestPersistence
                    .save(modelMapper.map(serviceRequestDto, ServiceRequestEntity.class));
        }catch(Exception ex){
            ex.printStackTrace();
        }

       List<ProviderCategory> list=providerCategoryPersistence.findByServiceCategory(result.getServiceCategory());
        if(!list.isEmpty()) {
            UserDto userDto=userServiceClient.getUserById(serviceRequestDto.getUserId());
            list.forEach(provider -> {
                notificationService.sendNotification(
                        provider.getProviderId(),
                        NEW_REQUEST,
                        String.format(userDto.getFirstName()+" "+userDto.getLastName()+" requested an order on "+serviceRequestDto.getRequestDate()+" at "+serviceRequestDto.getRequestTime()));
            });
        }
        return modelMapper.map(result,ServiceRequestDto.class);
    }

    public ServiceRequestDto findById(UUID id) {
        return modelMapper.map(serviceRequestPersistence.findById(id),ServiceRequestDto.class);
    }

    public Page<ServiceRequestDto> findAll(Pageable pageable) {
        return serviceRequestPersistence.findAll(pageable)
                .map(entity -> {
                    ServiceRequestDto dto = modelMapper.map(entity, ServiceRequestDto.class);
//                    dto.setServiceCategory(serviceCategoryService.getCategory(entity.getServiceCategory().getCategoryId()));
                    dto.setUserInfo(userServiceClient.getUserById(entity.getUserId()));
                    dto.setProviderInfo(userServiceClient.getUserById(entity.getProviderId()));
                    return dto;
                });
    }

    public ServiceRequestDto update(ServiceRequestDto serviceRequestDto) {
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(modelMapper.map(serviceRequestDto, ServiceRequestEntity.class))
                ,ServiceRequestDto.class);
    }

    public ServiceRequestDto acceptRequest(UUID requestId, UUID providerId,RequestStatus status) {
       ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);
       if(request.getStatus().equals(status)){
           throw new BadRequestException(SERVICE_REQUEST_ALREADY+status);
       }
        request.setStatus(status);
       request.setProviderId(providerId);
            UserDto userDto=userServiceClient.getUserById(providerId);
            if(userDto!=null){
                notificationService.sendNotification(
                        request.getUserId(),
                        REQUEST_ACCEPTED,
                        String.format(userDto.getFirstName()+" "+userDto.getLastName()+" has accepted your request "));
        }
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(request)
                ,ServiceRequestDto.class);
    }

    public ServiceRequestDto updateStatus(UUID requestId, RequestStatus status) {
        ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);
//        if (status != RequestStatus.Pending &&
//                status != RequestStatus.InProgress &&
//                status != RequestStatus.Completed) {
//            throw new BadRequestException("Status must be Pending, InProgress, or Completed");
//        }

        if(request.getStatus().equals(status)){
            throw new BadRequestException("Already same status is updated");
        }
//        ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);
        request.setStatus(status);
        return modelMapper.map(serviceRequestPersistence
                        .updateRequest(request)
                ,ServiceRequestDto.class);
    }
    public ServiceRequestDto cancelRequest(UUID requestId, UUID userId) {
        ServiceRequestEntity request= serviceRequestPersistence.findById(requestId);

        if (!request.getUserId().equals(userId)) {
            throw new BadRequestException(INVALID_USER_TO_CANCEL);
        }

        if (request.getStatus()==RequestStatus.Canceled) {
            throw new BadRequestException(SERVICE_REQUEST_ALREADY_CANCELED);
        }

        if (request.getStatus() == RequestStatus.Accepted) {
            throw new BadRequestException(REQUEST_ALREADY_ACCEPTED);
        }

        request.setStatus(RequestStatus.Canceled);
        ServiceRequestEntity updatedRequest = serviceRequestPersistence.updateRequest(request);
        try {
            notificationService.sendNotification(
                    userId,
                    REQUEST_CANCELLED,
                    "Your service request has been cancelled successfully"
            );
        } catch (Exception e) {
            log.error("Failed to send cancel request notification", e);
        }
        return modelMapper.map(updatedRequest
                ,ServiceRequestDto.class);
    }

    public Page<ServiceRequestDto> findByUser(UUID userId,Pageable pageable) {
        List<ReviewDto> review=userServiceClient.reviewByUser(userId);
        Map<UUID, ReviewDto> reviewMap = review.stream()
                .collect(Collectors.toMap(ReviewDto::getRequestedId, Function.identity()));
        Page<ServiceRequestEntity> page = serviceRequestPersistence.findAllByUserId(userId, pageable);

        // Batch fetch all categoryIds from the page
        List<UUID> categoryIds = page.getContent().stream()
                .map(entity -> entity.getServiceCategory() != null ? entity.getServiceCategory().getCategoryId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        // Batch fetch all categories (with images optimized as in ServiceCategoryService)
        List<ServiceCategoryDto> categories = serviceCategoryService.getAllCategory(categoryIds);
        Map<UUID, ServiceCategoryDto> categoryMap = categories.stream()
                .collect(Collectors.toMap(ServiceCategoryDto::getCategoryId, c -> c));

        List<ServiceRequestDto> dtoList = page.getContent().stream()
                .sorted(Comparator.comparing(ServiceRequestEntity::getRequestDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(entity -> {
                    ServiceRequestDto dto = modelMapper.map(entity, ServiceRequestDto.class);
                    // Set category details efficiently
                    if (entity.getServiceCategory() != null) {
                        ServiceCategoryDto catDto = categoryMap.get(entity.getServiceCategory().getCategoryId());
                        dto.setServiceCategory(catDto);
                    }
                    dto.setUserInfo(userServiceClient.getUserById(dto.getUserId()));
                    if (dto.getProviderId() != null) {
                        dto.setProviderInfo(userServiceClient.getUserById(dto.getProviderId()));
                    }
//                    ReviewDto matchingReview = reviewMap.get(dto.getRequestId());
//                    if (matchingReview != null) {
//                        dto.setRating(matchingReview.getRating());
//                    }
                    ReviewDto matchingReview = reviewMap.get(dto.getRequestId());

                    if (matchingReview == null && dto.getProviderId() != null) {
                        matchingReview = review.stream()
                                .filter(r -> Objects.equals(r.getProviderId(), dto.getProviderId())
                                        && Objects.equals(r.getUserId(), dto.getUserId()))
                                .findFirst()
                                .orElse(null);
                    }

                    dto.setRating(matchingReview != null ? matchingReview.getRating() : 0);

                    return dto;
                })
                .toList();

        return new PageImpl<>(dtoList, pageable, page.getTotalElements());
    }

    public List<ServiceRequestDto> findByProvider(UUID providerId) {
        return serviceRequestPersistence.findAllByProvider(providerId)
                .stream().map(entity->modelMapper.map(entity,ServiceRequestDto.class))
                .toList();
    }

    public Map<String, List<ServiceRequestDto>> findRequestedAndCompleted() {
        List<ServiceRequestEntity> requested = serviceRequestPersistence
                .findByStatusOrderByRequestDateDesc(RequestStatus.Requested);

        List<ServiceRequestEntity> completed = serviceRequestPersistence
                .findByStatusOrderByRequestDateDesc(RequestStatus.Completed);

        Map<String, List<ServiceRequestDto>> response = new HashMap<>();
        response.put("requested", requested.stream()
                .map(entity -> modelMapper.map(entity, ServiceRequestDto.class))
                .collect(Collectors.toList()));

        response.put("completed", completed.stream()
                .map(entity -> modelMapper.map(entity, ServiceRequestDto.class))
                .collect(Collectors.toList()));

        return response;
    }

//    public Map<String, List<ServiceRequestDto>> findByStatus(UUID userId) {
//        Map<String, List<ServiceRequestDto>> response = new HashMap<>();
//        UserDto user = userServiceClient.getUserById(userId);
//        List<ServiceRequestEntity> requested = serviceRequestPersistence
//                .findByStatusOrderByRequestDateDesc(RequestStatus.Requested);
//
//        // Filter for today or future dates
//        LocalDate today = LocalDate.now();
//        List<ServiceRequestEntity> filteredRequested = requested.stream()
//                .filter(request -> request.getRequestDate() != null && !request.getRequestDate().isBefore(today))
//                .filter(request -> isWithinRange(user.getPinCode(), request.getPinCode(), user.getServiceRange()))
//                .toList();
//
//        // Batch fetch all categoryIds from the filtered list
//        List<UUID> categoryIds = filteredRequested.stream()
//                .map(entity -> entity.getServiceCategory() != null ? entity.getServiceCategory().getCategoryId() : null)
//                .filter(Objects::nonNull)
//                .distinct()
//                .toList();
//        List<ServiceCategoryDto> categories = serviceCategoryService.getAllCategory(categoryIds);
//        Map<UUID, ServiceCategoryDto> categoryMap = categories.stream()
//                .collect(Collectors.toMap(ServiceCategoryDto::getCategoryId, c -> c));
//
//        // Cache for user info to avoid repeated remote calls
//        Map<UUID, UserDto> userDtoCache = new ConcurrentHashMap<>();
//
//        List<ServiceRequestDto> requestedDtos = filteredRequested.parallelStream()
//                .map(request -> {
//                    ServiceRequestDto dto = modelMapper.map(request, ServiceRequestDto.class);
//                    // Set category details efficiently
//                    if (request.getServiceCategory() != null) {
//                        ServiceCategoryDto catDto = categoryMap.get(request.getServiceCategory().getCategoryId());
//                        dto.setServiceCategory(catDto);
//                    }
//                    // Get and cache the user info
//                    UUID requestUserId = request.getUserId();
//                    UserDto requestUser = userDtoCache.computeIfAbsent(requestUserId,
//                            id -> userServiceClient.getUserById(id));
//                    dto.setUserInfo(requestUser);
//
//                    if (request.getProviderId() != null) {
//                        dto.setProviderInfo(user); // logged-in user
//                    }
//                    return dto;
//                })
//                .toList();
//
//        response.put("requested", requestedDtos);
//        return response;
//    }
//
//    private boolean isWithinRange(String pinCode1, String pinCode2, String serviceRange) {
//        Optional<double[]> coord1 = getCoordinatesByPincode(pinCode1);
//        Optional<double[]> coord2 = getCoordinatesByPincode(pinCode2);
//
//        if (coord1.isEmpty() || coord2.isEmpty()) {
//            throw new IllegalArgumentException("Coordinates not found for one of the pincodes");
//        }
//        double[] coords1 = coord1.get();
//        double[] coords2 = coord2.get();
//
//        double distance = calculateDistance(coords1[0], coords1[1], coords2[0], coords2[1]);
//        double rangeInKm = Double.parseDouble(serviceRange);
//        return distance <= rangeInKm;
//    }

    public Map<String, List<ServiceRequestDto>> findByStatus(UUID userId) {
        Map<String, List<ServiceRequestDto>> response = new HashMap<>();
        UserDto user = userServiceClient.getUserById(userId);

        // Fetch all requests with status "Requested"
        List<ServiceRequestEntity> requested = serviceRequestPersistence
                .findByStatusOrderByRequestDateDesc(RequestStatus.Requested);

        // Filter for today or future dates and within service range
        LocalDate today = LocalDate.now();
        List<ServiceRequestEntity> filteredRequested = requested.stream()
                .filter(request -> request.getRequestDate() != null && !request.getRequestDate().isBefore(today))
                .filter(request -> isWithinRange(user.getPinCode(), request.getPinCode(), user.getServiceRange()))
                .toList();

        // Fetch all unique category IDs
        List<UUID> categoryIds = filteredRequested.stream()
                .map(entity -> entity.getServiceCategory() != null ? entity.getServiceCategory().getCategoryId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<ServiceCategoryDto> categories = serviceCategoryService.getAllCategory(categoryIds);
        Map<UUID, ServiceCategoryDto> categoryMap = categories.stream()
                .collect(Collectors.toMap(ServiceCategoryDto::getCategoryId, c -> c));

        // Cache for user info to avoid repeated remote calls
        Map<UUID, UserDto> userDtoCache = new ConcurrentHashMap<>();

        // Map filtered requests to DTOs
        List<ServiceRequestDto> requestedDtos = filteredRequested.parallelStream()
                .map(request -> {
                    ServiceRequestDto dto = modelMapper.map(request, ServiceRequestDto.class);

                    // Set category details
                    if (request.getServiceCategory() != null) {
                        ServiceCategoryDto catDto = categoryMap.get(request.getServiceCategory().getCategoryId());
                        dto.setServiceCategory(catDto);
                    }

                    // Get and cache user info
                    UUID requestUserId = request.getUserId();
                    UserDto requestUser = userDtoCache.computeIfAbsent(requestUserId,
                            id -> userServiceClient.getUserById(id));
                    dto.setUserInfo(requestUser);

                    // Set provider info if available
                    if (request.getProviderId() != null) {
                        dto.setProviderInfo(user); // logged-in user
                    }

                    return dto;
                })
                .toList();

        response.put("requested", requestedDtos);
        return response;
    }

//    private boolean isWithinRange(String pinCode1, String pinCode2, String serviceRange) {
//        Optional<double[]> coord1 = getCoordinatesByPincode(pinCode1);
//        Optional<double[]> coord2 = getCoordinatesByPincode(pinCode2);
//
//        if (coord1.isEmpty() || coord2.isEmpty()) {
//            throw new IllegalArgumentException("Coordinates not found for one of the pincodes");
//        }
//
//        double[] coords1 = coord1.get();
//        double[] coords2 = coord2.get();
//
//        double distance = calculateDistance(coords1[0], coords1[1], coords2[0], coords2[1]);
//        double rangeInKm = Double.parseDouble(serviceRange);
//        return distance <= rangeInKm;
//    }

    private boolean isWithinRange(String pinCode1, String pinCode2, String serviceRange) {
        Optional<double[]> coord1 = getCoordinatesByPincode(pinCode1);
        Optional<double[]> coord2 = getCoordinatesByPincode(pinCode2);

        if (coord1.isEmpty() || coord2.isEmpty()) {
            log.warn("Coordinates not found for pinCode1={} or pinCode2={}", pinCode1, pinCode2);
            return false;
        }

        double[] coords1 = coord1.get();
        double[] coords2 = coord2.get();

        double distance = calculateDistance(coords1[0], coords1[1], coords2[0], coords2[1]);
        double rangeInKm = Double.parseDouble(serviceRange);
        return distance <= rangeInKm;
    }


    private Optional<double[]> getCoordinatesByPincode(String pinCode) {
        if (pinCodeCache.containsKey(pinCode)) {
            return Optional.of(pinCodeCache.get(pinCode));
        }
        try {
            String url = "https://nominatim.openstreetmap.org/search?" +
                    "postalcode=" + URLEncoder.encode(pinCode, StandardCharsets.UTF_8) +
                    "&country=India&format=json";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONArray jsonArray = new JSONArray(response.body());

            if (!jsonArray.isEmpty()) {
                JSONObject location = jsonArray.getJSONObject(0);
                double lat = Double.parseDouble(location.getString("lat"));
                double lon = Double.parseDouble(location.getString("lon"));
                double[] coords = new double[]{lat, lon};
                pinCodeCache.put(pinCode, coords);
                return Optional.of(coords);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the Earth in kilometers
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }


    public List<ServiceRequestDto> findByProviderByStatus(UUID providerId, RequestStatus status) {
        List<ServiceRequestEntity> requested = serviceRequestPersistence.findAllByProviderAndStatus(providerId, status);
        return requested.stream()
                .map(request -> {
                    ServiceRequestDto dto = modelMapper.map(request, ServiceRequestDto.class);
                    dto.setUserInfo(userServiceClient.getUserById(request.getUserId()));
                    dto.setProviderInfo(userServiceClient.getUserById(request.getProviderId()));
                    return dto;
                })
                .toList();
    }

    public String addTermsAndConditions(MultipartFile document) {
        if (document != null && !document.isEmpty()) {
            if (termsAndConditionsRepository.count() > 0) {
                throw new BadRequestException("A Terms and Conditions document already exists. Please delete it before uploading a new one.");
            }
            try {
                TermsAndConditions tc = new TermsAndConditions();
                tc.setFileName(document.getOriginalFilename());
                tc.setFileType(document.getContentType());
                tc.setData(document.getBytes());
                tc.setUploadedAt(LocalDateTime.now());
                termsAndConditionsRepository.save(tc);
                return "Terms and Conditions uploaded successfully!";
            } catch (IOException e) {
                throw new RuntimeException("Failed to store document", e);
            }
        } else {
            throw new IllegalArgumentException("Uploaded file is empty or null");
        }
    }

    public ResponseEntity<byte[]> getAllTermsAndConditions() {
        try {
        List<TermsAndConditions> product = termsAndConditionsRepository.findAll();
        if (!product.isEmpty() && product.get(0).getData() != null) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(product.get(0).getFileType()))
                    .body(product.get(0).getData());
        } else {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new byte[0]);
        }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    public String deleteAllTermsAndConditions() {
        termsAndConditionsRepository.deleteAll();
        return "Deleted successfully!";
    }


    public CountList getAllCount(UUID providerId) {
        int cancelled = serviceRequestPersistence
                .countByStatusAndProviderId(RequestStatus.Canceled, providerId);
        int completedCount = serviceRequestPersistence
                .countByStatusAndProviderId(RequestStatus.Completed, providerId);
        CountList count=new CountList();
        count.setCancelledCount(cancelled);
        count.setCompletedCount(completedCount);
        return count;
    }

    @Transactional
    public ServiceRequestDto rejectRequest(UUID requestId, UUID providerId) {
        ServiceRequestEntity request = serviceRequestPersistence.findById(requestId);

        if (request.getStatus() != RequestStatus.Requested) {
            throw new BadRequestException(SERVICE_REQUEST_NA);
        }

        if (requestRejectionRepository.existsByServiceRequestAndProviderId(request, providerId)) {
            throw new BadRequestException(SERVICE_REQUEST_ALREADY_REJECTED);
        }

        RequestRejection rejection = RequestRejection.builder()
                .serviceRequest(request)
                .providerId(providerId)
                .rejectedAt(LocalDateTime.now())
                .build();
        requestRejectionRepository.save(rejection);

        try {
            UserDto userDto = userServiceClient.getUserById(providerId);
            if (userDto != null) {
                notificationService.sendNotification(
                        request.getUserId(),
                        REQUEST_REJECTED,
                        String.format(userDto.getFirstName() + " " + userDto.getLastName() +
                                " has rejected your request: " + request.getInstructions())
                );
            }
        } catch (Exception e) {
            log.error("Failed to send rejection notification", e);
        }

        return modelMapper.map(
                serviceRequestPersistence.updateRequest(request),
                ServiceRequestDto.class
        );
    }
}
