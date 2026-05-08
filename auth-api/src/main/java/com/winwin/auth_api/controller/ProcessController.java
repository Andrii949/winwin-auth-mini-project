package com.winwin.auth_api.controller;

import com.winwin.auth_api.model.ProcessingLog;
import com.winwin.auth_api.model.User;
import com.winwin.auth_api.repos.ProcessingLogRepository;
import com.winwin.auth_api.repos.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ProcessController {

    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private final ProcessingLogRepository logRepository;

    @Value("${app.internal-token}")
    private String internalToken;

    @Value("${app.data-api.url}")
    private String dataApiUrl;

    public ProcessController(RestTemplate restTemplate,
                             UserRepository userRepository,
                             ProcessingLogRepository logRepository) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
        this.logRepository = logRepository;
    }

    @PostMapping("/process")
    public ResponseEntity<Map<String, String>> process(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UUID userId) {

        String text = body.get("text");
        if (text == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field 'text' is required");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> requestBody = Map.of("text", text);
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                dataApiUrl + "/api/transform",
                HttpMethod.POST,
                requestEntity,
                Map.class
        );

        Map<String, Object> responseBody = response.getBody();
        if (responseBody == null || !responseBody.containsKey("result")) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from data-api");
        }
        String result = (String) responseBody.get("result");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        ProcessingLog log = new ProcessingLog(user, text, result);
        logRepository.save(log);

        return ResponseEntity.ok(Map.of("result", result));
    }
}