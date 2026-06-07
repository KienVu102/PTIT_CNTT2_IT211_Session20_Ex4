package com.example.session20_ex4.service;

import com.example.session20_ex4.dto.LoginRequest;
import com.example.session20_ex4.dto.LoginResponse;
import com.example.session20_ex4.dto.RefreshTokenRequest;
import com.example.session20_ex4.dto.RefreshTokenResponse;
import com.example.session20_ex4.entity.Student;
import com.example.session20_ex4.entity.StudentToken;
import com.example.session20_ex4.repository.StudentRepository;
import com.example.session20_ex4.repository.StudentTokenRepository;
import com.example.session20_ex4.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       StudentRepository studentRepository,
                       StudentTokenRepository studentTokenRepository,
                       JwtUtil jwtUtil,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.studentRepository = studentRepository;
        this.studentTokenRepository = studentTokenRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        String accessToken = jwtUtil.generateAccessToken(student.getId(), student.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(student.getId(), student.getEmail());

        StudentToken studentToken = new StudentToken();
        studentToken.setTokenString(refreshToken);
        studentToken.setStudent(student);
        studentToken.setIsRevoked(false);
        studentToken.setIsExpired(false);
        studentTokenRepository.save(studentToken);

        return new LoginResponse(accessToken, refreshToken, student.getEmail(), student.getFullName());
    }

    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        String email = jwtUtil.extractEmail(refreshToken);
        String tokenType = jwtUtil.extractTokenType(refreshToken);

        if (!"refresh".equals(tokenType)) {
            throw new RuntimeException("Invalid token type");
        }

        StudentToken studentToken = studentTokenRepository.findByTokenString(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (studentToken.getIsRevoked() || studentToken.getIsExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        String newAccessToken = jwtUtil.generateAccessToken(student.getId(), student.getEmail());

        return new RefreshTokenResponse(newAccessToken);
    }

    @Transactional
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            Student student = studentRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            List<StudentToken> activeTokens = studentTokenRepository
                    .findByStudentIdAndIsRevokedFalseAndIsExpiredFalse(student.getId());

            activeTokens.stream()
                    .forEach(token -> {
                        token.setIsRevoked(true);
                        studentTokenRepository.save(token);
                    });

            SecurityContextHolder.clearContext();
        }
    }
}
