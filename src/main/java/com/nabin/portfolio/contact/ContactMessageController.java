package com.nabin.portfolio.contact;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the contact form submission endpoint.
 *
 * Architecture notes:
 * - Mapped to /api/contact for a clean, RESTful namespace.
 * - Uses @Valid to trigger Bean Validation on the incoming request body.
 *   Validation failures throw MethodArgumentNotValidException, which is
 *   caught by the GlobalExceptionHandler and returned as a 400 response.
 * - Delegates persistence to {@link ContactMessageService}.
 */
@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactMessageController {

    private final ContactMessageService contactMessageService;

    /**
     * POST /api/contact
     *
     * Accepts a contact form submission as JSON. The request body is
     * validated against the constraints on {@link ContactMessage}
     * (@NotBlank, @Email). On success, the message is persisted and
     * a 201 Created status is returned with a confirmation string.
     *
     * @param contactMessage the validated contact message from the request body
     * @return HTTP 201 with a success confirmation string
     */
    @PostMapping
    public ResponseEntity<String> submitContactMessage(
            @Valid @RequestBody ContactMessage contactMessage) {
        contactMessageService.saveMessage(contactMessage);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Message received successfully. Thank you for reaching out!");
    }
}
