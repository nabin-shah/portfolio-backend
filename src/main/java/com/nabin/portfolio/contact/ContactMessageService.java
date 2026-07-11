package com.nabin.portfolio.contact;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service layer encapsulating business logic for contact messages.
 *
 * Architecture notes:
 * - Sits between the Controller and Repository layers per the
 *   feature-by-layer design in PROJECT_SPEC.md.
 * - Even though the logic is thin today (save only), having a service
 *   layer gives us a clean place to add future concerns like rate-limiting,
 *   notification emails, or spam filtering without touching the controller.
 */
@Service
@RequiredArgsConstructor
public class ContactMessageService {

    private final ContactMessageRepository contactMessageRepository;

    /**
     * Persists a new contact message.
     * The {@link ContactMessage#onCreate()} @PrePersist callback automatically
     * sets the createdAt timestamp.
     *
     * @param contactMessage the validated contact message to save
     * @return the saved message with its generated ID and createdAt populated
     */
    public ContactMessage saveMessage(ContactMessage contactMessage) {
        return contactMessageRepository.save(contactMessage);
    }
}
