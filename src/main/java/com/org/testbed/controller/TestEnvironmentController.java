package com.org.testbed.controller;

import com.org.testbed.model.TestEnvironmentRequest;
import com.org.testbed.model.TestEnvironmentResponse;
import com.org.testbed.service.TestEnvironmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/environments")
public class TestEnvironmentController {
    @Autowired
    private TestEnvironmentService testEnvironmentService;

    @PostMapping
    public TestEnvironmentResponse create(@RequestBody TestEnvironmentRequest request) {
        return testEnvironmentService.createEnvironment(request);
    }
}
