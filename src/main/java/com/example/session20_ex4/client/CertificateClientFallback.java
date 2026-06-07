package com.example.session20_ex4.client;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class CertificateClientFallback implements CertificateClient {

    @Override
    public Map<String, Object> generateCertificate(Map<String, String> request) {
        Map<String, Object> fallbackResponse = new LinkedHashMap<>();
        fallbackResponse.put("id", UUID.randomUUID().toString());
        fallbackResponse.put("student_name", request.get("student_name"));
        fallbackResponse.put("course_title", request.get("course_title"));
        fallbackResponse.put("certificate_url", "https://certificates.elearning.com/fallback/" + UUID.randomUUID().toString());
        fallbackResponse.put("note", "Generated via fallback - external certificate service unavailable");
        return fallbackResponse;
    }
}
