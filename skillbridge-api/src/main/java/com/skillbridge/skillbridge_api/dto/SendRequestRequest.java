package com.skillbridge.skillbridge_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SendRequestRequest {

    @NotNull(message = "Receiver is required")
    private Long receiverId;

    @NotNull(message = "Choose the skill you offer")
    private Long offeredSkillId;

    @NotNull(message = "Choose the skill you want to learn")
    private Long wantedSkillId;

    @Size(max = 500, message = "Message must be at most 500 characters")
    private String message;

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public Long getOfferedSkillId() { return offeredSkillId; }
    public void setOfferedSkillId(Long offeredSkillId) { this.offeredSkillId = offeredSkillId; }
    public Long getWantedSkillId() { return wantedSkillId; }
    public void setWantedSkillId(Long wantedSkillId) { this.wantedSkillId = wantedSkillId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
