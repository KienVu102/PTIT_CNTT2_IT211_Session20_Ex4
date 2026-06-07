package com.example.session20_ex4.security;

import com.example.session20_ex4.repository.StudentTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final StudentTokenRepository studentTokenRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, StudentTokenRepository studentTokenRepository) {
        this.jwtUtil = jwtUtil;
        this.studentTokenRepository = studentTokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String email = null;
        String jwt = null;

        try {
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                jwt = authorizationHeader.substring(7);
                email = jwtUtil.extractEmail(jwt);
            }

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtUtil.validateToken(jwt, email)) {
                    String tokenType = jwtUtil.extractTokenType(jwt);
                    
                    if ("access".equals(tokenType)) {
                        Long studentId = jwtUtil.extractStudentId(jwt);

                        // If the student has at least one non-revoked, non-expired refresh token in DB,
                        // consider the session active and allow the access token.
                        boolean hasActiveSession = studentTokenRepository
                                .findByStudentIdAndIsRevokedFalseAndIsExpiredFalse(studentId)
                                .stream()
                                .findAny()
                                .isPresent();

                        if (hasActiveSession) {
                            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"))
                            );
                            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authToken);
                        } else {
                            System.out.println("No active session found for studentId: " + studentId);
                        }
                    } else {
                        System.out.println("Token type is not access: " + tokenType);
                    }
                } else {
                    System.out.println("Token validation failed");
                }
            }
        } catch (Exception e) {
            System.out.println("JWT processing exception: " + e.getMessage());
            e.printStackTrace();
        }

        filterChain.doFilter(request, response);
    }
}
