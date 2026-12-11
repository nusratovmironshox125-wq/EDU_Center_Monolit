package uz.educenter.notification.notification.entity;

public enum NotificationStatus {
    /** Waiting for its sender. */
    PENDING,
    SENT,
    FAILED,
    /** Not delivered on purpose, for example no mail server configured (only logged). */
    SKIPPED
}
