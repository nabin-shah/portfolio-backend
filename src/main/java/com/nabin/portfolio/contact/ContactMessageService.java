package com.nabin.portfolio.contact;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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
     * Retrieves all contact messages from the database.
     * Used by the admin endpoint to view submissions.
     *
     * @return a list of all {@link ContactMessage} entities
     */
    public List<ContactMessage> getAllMessages() {
        return contactMessageRepository.findAll();
    }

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

    /**
     * Deletes a contact message by ID.
     * Used by the admin dashboard to clean up the inbox.
     *
     * @param id the ID of the message to delete
     */
    public void deleteMessage(Long id) {
        if (!contactMessageRepository.existsById(id)) {
            throw new RuntimeException("Message not found with id: " + id);
        }
        contactMessageRepository.deleteById(id);
    }
    /**
     * Retrieves a specific contact message by ID.
     * 
     * @param id the ID of the message
     * @return the ContactMessage entity
     */
    public ContactMessage getMessageById(Long id) {
        return contactMessageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found with id: " + id));
    }
}
