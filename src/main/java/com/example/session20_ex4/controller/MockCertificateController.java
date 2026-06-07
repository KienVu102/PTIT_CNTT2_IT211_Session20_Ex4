package com.example.session20_ex4.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/mock")
public class MockCertificateController {

    @PostMapping("/certificates")
    public ResponseEntity<Map<String, Object>> generateCertificate(@RequestBody Map<String, String> request) {
        String studentName = request.get("student_name");
        String courseTitle = request.get("course_title");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", UUID.randomUUID().toString());
        response.put("student_name", studentName);
        response.put("course_title", courseTitle);
        response.put("certificate_url", "https://certificates.mockapi.io/pdf/" + UUID.randomUUID().toString());
        response.put("issued_at", java.time.LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }
}
