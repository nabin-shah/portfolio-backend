package com.nabin.portfolio.contact;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO for the admin reply payload from the React dashboard.
 */
@Data
public class ReplyRequest {

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Message is required")
    private String message;
}
