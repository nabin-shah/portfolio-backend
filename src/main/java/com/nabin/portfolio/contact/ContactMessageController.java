package com.nabin.portfolio.contact;

import com.nabin.portfolio.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing contact message endpoints.
 *
 * Architecture notes:
 * - POST /api/contact is publicly accessible (configured in SecurityConfig)
 *   for visitor form submissions.
 * - GET /api/admin/messages is restricted to ROLE_ADMIN (caught by the
 *   .anyRequest().hasRole("ADMIN") rule in SecurityConfig) so only
 *   authenticated admins can read submitted messages.
 * - Uses @Valid to trigger Bean Validation on the incoming request body.
 *   Validation failures throw MethodArgumentNotValidException, which is
 *   caught by the GlobalExceptionHandler and returned as a 400 response.
 * - Delegates persistence to {@link ContactMessageService}.
 * - After a successful database save, triggers asynchronous email
 *   notifications via {@link EmailService}.
 */
@RestController
@RequiredArgsConstructor
public class ContactMessageController {

    private final ContactMessageService contactMessageService;
    private final EmailService emailService;

    /**
     * POST /api/contact
     *
     * Publicly accessible endpoint for contact form submissions.
     * Validates the request body, persists to PostgreSQL, triggers
     * async email notifications, and returns 201 Created.
     *
     * @param contactMessage the validated contact message from the request body
     * @return HTTP 201 with a success confirmation string
     */
    @PostMapping("/api/contact")
    public ResponseEntity<String> submitContactMessage(
            @Valid @RequestBody ContactMessage contactMessage) {

        // 1. Persist to PostgreSQL first (ensures data is safe before emailing)
        ContactMessage savedMessage = contactMessageService.saveMessage(contactMessage);

        // 2. Fire async email notifications (non-blocking)
        emailService.sendAdminAlert(savedMessage);
        emailService.sendUserConfirmation(
                savedMessage.getSenderEmail(),
                savedMessage.getSenderName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Message received successfully. Thank you for reaching out!");
    }

    /**
     * GET /api/admin/messages
     *
     * Admin-only endpoint to retrieve all contact messages.
     * Protected by Spring Security — requires a valid JWT with ROLE_ADMIN.
     * Returns messages ordered by database insertion (newest entries last).
     *
     * @return HTTP 200 with a list of all contact messages
     */
    @GetMapping("/api/admin/messages")
    public ResponseEntity<List<ContactMessage>> getAllMessages() {
        List<ContactMessage> messages = contactMessageService.getAllMessages();
        return ResponseEntity.ok(messages);
    }

    /**
     * DELETE /api/admin/messages/{id}
     *
     * Admin-only endpoint to delete a specific contact message.
     * Protected by Spring Security — requires a valid JWT with ROLE_ADMIN.
     *
     * @param id the ID of the message to delete
     * @return HTTP 204 No Content on success
     */
    @DeleteMapping("/api/admin/messages/{id}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long id) {
        contactMessageService.deleteMessage(id);
        return ResponseEntity.noContent().build();
    }
    /**
     * POST /api/admin/messages/{id}/reply
     *
     * Admin-only endpoint to send a direct reply to a contact message.
     * Protected by Spring Security — requires a valid JWT with ROLE_ADMIN.
     *
     * @param id the ID of the message to reply to
     * @param request the subject and body of the reply
     * @return HTTP 200 OK on success
     */
    @PostMapping("/api/admin/messages/{id}/reply")
    public ResponseEntity<Void> replyToMessage(
            @PathVariable Long id,
            @Valid @RequestBody ReplyRequest request) {
        
        ContactMessage msg = contactMessageService.getMessageById(id);
        emailService.sendAdminReply(msg.getSenderEmail(), request.getSubject(), request.getMessage());
        return ResponseEntity.ok().build();
    }
}
