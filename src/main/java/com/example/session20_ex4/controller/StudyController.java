package com.example.session20_ex4.controller;

import com.example.session20_ex4.dto.CertificateResponse;
import com.example.session20_ex4.dto.ProgressResponse;
import com.example.session20_ex4.service.StudyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/elearning/study")
public class StudyController {

    private final StudyService studyService;

    public StudyController(StudyService studyService) {
        this.studyService = studyService;
    }

    @GetMapping("/my-progress")
    public ResponseEntity<ProgressResponse> getMyProgress(Authentication authentication) {
        ProgressResponse response = studyService.getMyProgress(authentication);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<CertificateResponse> claimCertificate(
            @PathVariable Long courseId,
            Authentication authentication) {
        CertificateResponse response = studyService.claimCertificate(courseId, authentication);
        return ResponseEntity.ok(response);
    }
}
