package com.example.session20_ex4.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "certificateClient", url = "${feign.client.certificate.url:https://6752f841f3754fcea7ba3e01.mockapi.io/api/v1}", fallback = CertificateClientFallback.class)
public interface CertificateClient {

    @PostMapping("/certificates")
    Map<String, Object> generateCertificate(@RequestBody Map<String, String> request);
}
