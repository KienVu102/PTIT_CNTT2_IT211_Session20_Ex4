package com.example.session20_ex4.dto;

public class CertificateResponse {
    private String message;
    private String certificateUrl;

    public CertificateResponse() {
    }

    public CertificateResponse(String message, String certificateUrl) {
        this.message = message;
        this.certificateUrl = certificateUrl;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCertificateUrl() {
        return certificateUrl;
    }

    public void setCertificateUrl(String certificateUrl) {
        this.certificateUrl = certificateUrl;
    }
}
