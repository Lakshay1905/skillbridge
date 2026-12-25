package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.enums.SessionStatus;
import jakarta.validation.constraints.NotNull;

public class SessionStatusRequest {

    @NotNull(message = "Status is required")
    private SessionStatus status;

    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }
}
