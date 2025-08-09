package com.org.testbed.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestEnvironmentResponse {
    private String envId;
    private Map<String, Object> services;
    private long expiresAt;
}
