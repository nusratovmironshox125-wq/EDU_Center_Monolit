package uz.educenter.notification.delivery;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import uz.educenter.common.directory.UserDirectory;
import uz.educenter.common.directory.UserProfile;
import uz.educenter.notification.config.AsyncConfig;
import uz.educenter.notification.config.NotificationProperties;
import uz.educenter.notification.notification.entity.Notification;
import uz.educenter.notification.notification.entity.NotificationChannel;
import uz.educenter.notification.notification.service.NotificationService;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * HTML email built from a FreeMarker template ({@link MailRenderer}). In development MailHog catches it
 * ({@code spring.mail.host}); without a mail server the message is only logged (status SKIPPED).
 */
@Slf4j
@Component
public class EmailSender implements NotificationSender {

    private final NotificationService notifications;
    private final UserDirectory users;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final MailRenderer renderer;
    private final NotificationProperties properties;

    public EmailSender(NotificationService notifications, UserDirectory users,
                       ObjectProvider<JavaMailSender> mailSender, MailRenderer renderer,
                       NotificationProperties properties) {
        this.notifications = notifications;
        this.users = users;
        this.mailSender = mailSender;
        this.renderer = renderer;
        this.properties = properties;
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public boolean canReach(UUID userId) {
        return profile(userId).map(UserProfile::getEmail).filter(e -> !e.isBlank()).isPresent();
    }

    @Override
    @Async(AsyncConfig.EXECUTOR)
    public void deliver(UUID notificationId) {
        Optional<Notification> found = notifications.find(notificationId);
        if (found.isEmpty()) {
            return;
        }
        Notification notification = found.get();
        Optional<UserProfile> recipient = profile(notification.getUserId())
                .filter(p -> p.getEmail() != null && !p.getEmail().isBlank());
        if (recipient.isEmpty()) {
            notifications.markSkipped(notificationId, "No email address");
            return;
        }
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Email (no mail server configured) to {}: {}", recipient.get().getEmail(),
                    notification.getTitle());
            notifications.markSkipped(notificationId, "No mail server, message only logged");
            return;
        }
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(properties.email().from());
            helper.setTo(recipient.get().getEmail());
            helper.setSubject(notification.getTitle());
            helper.setText(renderer.render(recipient.get().getFullName(), notification.getTitle(),
                    notification.getBody()), true);
            sender.send(message);
            notifications.markSent(notificationId);
        } catch (MessagingException | MailException ex) {
            log.warn("Email {} failed: {}", notificationId, ex.getMessage());
            notifications.markFailed(notificationId, ex.getMessage());
        }
    }

    private Optional<UserProfile> profile(UUID userId) {
        return Optional.ofNullable(users.findAll(List.of(userId)).get(userId));
    }
}
