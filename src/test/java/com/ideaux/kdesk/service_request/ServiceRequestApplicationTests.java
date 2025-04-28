package com.ideaux.kdesk.service_request;

import com.ideaux.kdesk.service_request.client.NotificationServiceClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class ServiceRequestApplicationTests {
	@MockBean
	private NotificationServiceClient notificationServiceClient;
	@Test
	void contextLoads() {
	}

}
