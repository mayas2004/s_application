package com.appointment.system;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StressTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @RepeatedTest(10)
    public void testMultiplePingRequests() {
        var response = restTemplate.getForEntity("/ping", String.class);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    public void testConcurrentAccess() throws InterruptedException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                var response = restTemplate.getForEntity("/ping", String.class);
                assertEquals(200, response.getStatusCode().value());
            });
        }
        
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
    }
    
    @Test
    public void testApiEndpointStress() {
        for (int i = 0; i < 50; i++) {
            var response = restTemplate.getForEntity("/api/test", String.class);
            assertEquals(200, response.getStatusCode().value());
        }
    }
}