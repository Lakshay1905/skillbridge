package com.skillbridge.skillbridge_api.dto;

public record MessageResponse(String message, String resetPath) {
    public MessageResponse(String message) {
        this(message, null);
    }
}
