package com.org.testbed.service;

import com.org.testbed.model.TestEnvironmentRequest;
import com.org.testbed.model.TestEnvironmentResponse;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TestEnvironmentService {
    private static class RunningEnvironment {
        String envId;
        PostgreSQLContainer<?> postgresContainer;
        long expiresAt;

        RunningEnvironment(String envId, PostgreSQLContainer<?> container, long expiresAt) {
            this.envId = envId;
            this.postgresContainer = container;
            this.expiresAt = expiresAt;
        }
    }

    private final Map<String, RunningEnvironment> environments = new ConcurrentHashMap<>();

    public TestEnvironmentResponse createEnvironment(TestEnvironmentRequest request) {
        String envId = UUID.randomUUID().toString();
        long expiresAt = Instant.now().getEpochSecond() + request.getTtl();

        Map<String, Object> serviceDetails = new HashMap<>();

        if (request.getServices().contains("postgres")) {
            PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

            postgres.start();

            serviceDetails.put("postgres", Map.of(
                    "host", postgres.getHost(),
                    "port", postgres.getFirstMappedPort(),
                    "username", postgres.getUsername(),
                    "password", postgres.getPassword(),
                    "dbName", postgres.getDatabaseName()
            ));

            environments.put(envId, new RunningEnvironment(envId, postgres, expiresAt));
        }

        TestEnvironmentResponse response = new TestEnvironmentResponse();
        response.setEnvId(envId);
        response.setServices(serviceDetails);
        response.setExpiresAt(expiresAt);

        return response;
    }

    // Cleans up expired environments every minute
    @Scheduled(fixedRate = 60_000)
    public void cleanupExpiredEnvironments() {
        long now = Instant.now().getEpochSecond();
        for (String id : new ArrayList<>(environments.keySet())) {
            RunningEnvironment env = environments.get(id);
            if (env.expiresAt < now) {
                System.out.println("Shutting down expired env: " + id);
                env.postgresContainer.stop();
                environments.remove(id);
            }
        }
    }
}
