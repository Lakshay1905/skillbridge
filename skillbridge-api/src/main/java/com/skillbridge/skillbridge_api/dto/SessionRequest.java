package com.skillbridge.skillbridge_api.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class SessionRequest {

    @NotBlank(message = "Topic is required")
    @Size(max = 150, message = "Topic must be at most 150 characters")
    private String topic;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    @NotNull(message = "Date and time are required")
    private LocalDateTime scheduledAt;

    @NotNull(message = "Duration is required")
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 480, message = "Duration must be at most 480 minutes")
    private Integer durationMinutes;

    @Size(max = 500, message = "Meeting link must be at most 500 characters")
    @Pattern(regexp = "^(https?://\\S+)?$", message = "Meeting link must start with http:// or https://")
    private String meetingLink;

    private Long skillId;

    public Long getSkillId() { return skillId; }
    public void setSkillId(Long skillId) { this.skillId = skillId; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }
}
