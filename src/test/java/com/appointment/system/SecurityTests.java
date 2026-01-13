package com.appointment.system;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SecurityTests {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    public void testUnauthorizedAccess() {
        ResponseEntity<String> response = restTemplate.getForEntity(
            "/api/admin/appointments", String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
    
    @Test
    public void testPingEndpoint() {
        ResponseEntity<String> response = restTemplate.getForEntity("/ping", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("pong 🏓", response.getBody());
    }
    
    @Test
    public void testPublicEndpoints() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/test", Map.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue((Boolean) response.getBody().get("success"));
    }
    
    @Test
    public void testLoginWithWrongCredentials() {
        Map<String, String> loginRequest = Map.of(
            "username", "wrongUser",
            "password", "wrongPass"
        );
        
        ResponseEntity<Map> response = restTemplate.postForEntity(
            "/api/auth/login",
            loginRequest,
            Map.class
        );
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse((Boolean) response.getBody().get("success"));
    }
}