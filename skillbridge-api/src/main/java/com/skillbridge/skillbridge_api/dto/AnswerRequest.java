package com.skillbridge.skillbridge_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AnswerRequest {

    @NotBlank(message = "Answer is required")
    @Size(max = 2000, message = "Answer must be at most 2000 characters")
    private String body;

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
