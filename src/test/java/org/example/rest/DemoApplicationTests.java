package org.example.rest;  // ← подставьте ваш реальный пакет

import org.example.rest.model.Authorities;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthorizationServiceApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    private static GenericContainer<?> devContainer;
    private static GenericContainer<?> prodContainer;

    @BeforeAll
    static void setUp() {
        devContainer = new GenericContainer<>(DockerImageName.parse("devapp:latest"))
                .withExposedPorts(8080);
        devContainer.start();

        prodContainer = new GenericContainer<>(DockerImageName.parse("prodapp:latest"))
                .withExposedPorts(8081);
        prodContainer.start();
    }

    @Test
    void testDevAuthorizeEndpoint() {
        int devPort = devContainer.getMappedPort(8080);
        String baseUrl = "http://localhost:" + devPort;

        String url = baseUrl + "/authorize?user=john&password=secret123";

        ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(((List<?>) response.getBody()).isEmpty()); 

        assertTrue(response.getBody().stream().allMatch(item -> item instanceof String ||
                                                                item instanceof Authorities));

        System.out.println("Dev authorize response: " + response.getBody());
    }

    @Test
    void testProdAuthorizeEndpoint() {
        int prodPort = prodContainer.getMappedPort(8081);
        String baseUrl = "http://localhost:" + prodPort;

        
        String url = baseUrl + "/authorize?user=john&password=secret123";

        ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);

        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(((List<?>) response.getBody()).isEmpty());

        System.out.println("Prod authorize response: " + response.getBody());
    }

    
    @Test
    void testDevAuthorizeWithoutParameters_shouldReturn400() {
        int devPort = devContainer.getMappedPort(8080);
        String url = "http://localhost:" + devPort + "/authorize";  // без параметров

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCodeValue());
        
        assertTrue(response.getBody().contains("Required request parameter"));
    }
}