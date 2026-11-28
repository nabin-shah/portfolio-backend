package com.nabin.portfolio.service;

import com.nabin.portfolio.contact.ContactMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Asynchronous email notification service for contact form submissions.
 *
 * Architecture notes:
 * - Both email methods are @Async so they execute on a separate thread pool
 * (enabled by @EnableAsync on PortfolioApplication). This ensures the
 * HTTP response is returned immediately without waiting for SMTP delivery.
 * - Failures are caught and logged rather than propagated, so a transient
 * SMTP error never causes the contact form API to return a 500 error.
 * - Lives in a shared 'service' package because it's a cross-cutting concern
 * used by the contact feature but not owned by it.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.mail.from}")
    private String fromEmail;

    /**
     * Sends an instant alert email to the admin when a new contact form
     * message is submitted and saved to the database.
     *
     * @param message the persisted ContactMessage (with ID and timestamp populated)
     */
    @Async
    public void sendAdminAlert(ContactMessage message) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(adminEmail);
            mail.setReplyTo(message.getSenderEmail());
            mail.setSubject("Portfolio Contact Alert — New message from " + message.getSenderName());
            mail.setText(String.format(
                    """
                            You have received a new contact form submission on your portfolio.

                            ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                            From:       %s
                            Email:      %s
                            Message ID: #%d
                            Received:   %s
                            ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

                            Message:
                            %s

                            ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                            This is an automated notification from your self-hosted portfolio server.
                            """,
                    message.getSenderName(),
                    message.getSenderEmail(),
                    message.getId(),
                    message.getCreatedAt(),
                    message.getMessageBody()));

            mailSender.send(mail);
            log.info("Admin alert email sent for contact message #{}", message.getId());
        } catch (Exception e) {
            log.error("Failed to send admin alert email for message #{}: {}",
                    message.getId(), e.getMessage(), e);
        }
    }

    /**
     * Sends a professional auto-responder confirmation email to the visitor
     * who submitted the contact form, thanking them for reaching out.
     *
     * @param senderEmail the visitor's email address
     * @param senderName  the visitor's name
     */
    @Async
    public void sendUserConfirmation(String senderEmail, String senderName) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(senderEmail);
            mail.setSubject("Thank you for reaching out, " + senderName + "!");
            mail.setText(String.format(
                    """
                            Hi %s,

                            Thank you for reaching out through my portfolio website. I've received \
                            your message and it has been securely stored on my self-hosted server.

                            I typically respond within 24–48 hours. If your inquiry is time-sensitive, \
                            feel free to follow up by replying to this email.

                            Best regards,
                            Nabin Shah

                            ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                            This is an automated confirmation from my portfolio server.
                            Please do not reply to this email if you did not submit a contact form.
                            """,
                    senderName));

            mailSender.send(mail);
            log.info("Confirmation email sent to {}", senderEmail);
        } catch (Exception e) {
            log.error("Failed to send confirmation email to {}: {}",
                    senderEmail, e.getMessage(), e);
        }
    }

    /**
     * Sends a direct reply from the admin dashboard to the visitor.
     *
     * @param toEmail     the visitor's email address
     * @param subject     the subject of the email
     * @param messageBody the body of the email
     */
    @Async
    public void sendAdminReply(String toEmail, String subject, String messageBody) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(toEmail);
            mail.setSubject(subject);
            mail.setText(messageBody + "\n\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\nNabin Shah | Full-Stack Developer");

            mailSender.send(mail);
            log.info("Admin reply sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send admin reply to {}: {}",
                    toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }
}
