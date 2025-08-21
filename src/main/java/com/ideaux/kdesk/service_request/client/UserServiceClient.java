package com.ideaux.kdesk.service_request.client;

import com.ideaux.kdesk.service_request.model.DashboardDetails;
import com.ideaux.kdesk.service_request.model.ReviewDto;
import com.ideaux.kdesk.service_request.model.UserDto;
import com.ideaux.kdesk.service_request.model.UserEntity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@FeignClient(name = "user-service")
//@FeignClient(name = "user-service",url = "https://kdeskinnovations.in/user-service")
public interface UserServiceClient {

    @GetMapping("/user/{userId}")
    public UserDto getUserById(@PathVariable(required = false) UUID userId);

    @GetMapping("/user/dashboard/user-count")
    public ResponseEntity<DashboardDetails> getUserStatisticsCount(@RequestParam String timeDuration);

    @GetMapping("/review/user/{userId}")
    public List<ReviewDto> reviewByUser(@PathVariable("userId") UUID userId);

    @GetMapping("/user/intimation/{userIds}")
    public ResponseEntity<List<UserEntity>> getLatestUserIntimation(@PathVariable(required = false) List<UUID> userIds);

}
