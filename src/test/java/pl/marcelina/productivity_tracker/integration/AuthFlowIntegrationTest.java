package pl.marcelina.productivity_tracker.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class AuthFlowIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void fullAuthFlow_registerLoginAndAccessProtectedEndpoint() {
        String baseUrl = "http://localhost:" + port;

        String username = "test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        String registerBody = """
        {"username": "%s", "password": "haslo12345"}
        """.formatted(username);

        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> registerResponse = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                new HttpEntity<>(registerBody, jsonHeaders),
                String.class
        );
        System.out.println("Registration status: " + registerResponse.getStatusCode());
        System.out.println("Registration body: " + registerResponse.getBody());
        assertThat(registerResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> loginResponse = restTemplate.postForEntity(
                baseUrl + "/auth/login",
                new HttpEntity<>(registerBody, jsonHeaders),
                String.class
        );
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResponse.getBody()).contains("token");

        ResponseEntity<String> unauthorizedResponse = restTemplate.getForEntity(
                baseUrl + "/tasks", String.class
        );
        assertThat(unauthorizedResponse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}