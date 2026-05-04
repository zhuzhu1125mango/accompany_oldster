package com.example.backend.dto;

public class CancelOrderDTO {
    private String cancelReason;

    public CancelOrderDTO() {
    }

    public CancelOrderDTO(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}