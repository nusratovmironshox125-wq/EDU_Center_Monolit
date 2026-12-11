package uz.educenter.notification.notification.dto;

import uz.educenter.notification.notification.entity.NotificationChannel;
import uz.educenter.notification.notification.entity.NotificationType;

import java.util.Set;
import java.util.UUID;

/**
 * A message for one user over the wanted channels. {@code NotificationPlanner} drops channels the user can not
 * be reached on (no email address).
 */
public record NotificationRequest(UUID userId, NotificationType type, String title, String body,
                                  Set<NotificationChannel> channels) {

    public NotificationRequest {
        channels = Set.copyOf(channels);
    }
}
