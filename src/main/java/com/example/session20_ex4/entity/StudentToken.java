package com.example.session20_ex4.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student_tokens")
public class StudentToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_string", unique = true, nullable = false)
    private String tokenString;

    @Column(name = "is_revoked")
    private Boolean isRevoked = false;

    @Column(name = "is_expired")
    private Boolean isExpired = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    public StudentToken() {
    }

    public StudentToken(Long id, String tokenString, Boolean isRevoked, Boolean isExpired, Student student) {
        this.id = id;
        this.tokenString = tokenString;
        this.isRevoked = isRevoked;
        this.isExpired = isExpired;
        this.student = student;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTokenString() {
        return tokenString;
    }

    public void setTokenString(String tokenString) {
        this.tokenString = tokenString;
    }

    public Boolean getIsRevoked() {
        return isRevoked;
    }

    public void setIsRevoked(Boolean isRevoked) {
        this.isRevoked = isRevoked;
    }

    public Boolean getIsExpired() {
        return isExpired;
    }

    public void setIsExpired(Boolean isExpired) {
        this.isExpired = isExpired;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}
