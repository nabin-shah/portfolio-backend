package com.nabin.portfolio.contact;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

/**
 * JPA entity representing an inbound contact form submission.
 *
 * Architecture notes:
 * - Lives in the 'contact' feature package per the feature-by-layer structure.
 * - Table and column names use snake_case; Java properties use camelCase.
 * - createdAt is automatically set before initial persistence via @PrePersist,
 *   so callers never need to set it manually.
 * - Bean Validation annotations (@NotBlank, @Email) are applied here so that
 *   @Valid on the controller endpoint triggers MethodArgumentNotValidException
 *   when the request body is malformed.
 */
@Entity
@Table(name = "contact_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Sender name is required")
    @Column(name = "sender_name", nullable = false)
    private String senderName;

    @NotBlank(message = "Sender email is required")
    @Email(message = "Sender email must be a valid email address")
    @Column(name = "sender_email", nullable = false)
    private String senderEmail;

    /**
     * The body of the contact message, stored as TEXT for longer content.
     */
    @NotBlank(message = "Message body is required")
    @Column(name = "message_body", columnDefinition = "TEXT", nullable = false)
    private String messageBody;

    /**
     * Timestamp recorded when the message is first persisted.
     * Managed automatically by the @PrePersist lifecycle callback —
     * not settable by external callers.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * JPA lifecycle callback: sets the creation timestamp just before
     * the entity is inserted into the database.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
