package de.dustinfeucht.jetbrainsyoutrack.dto;

import java.io.Serializable;

/**
 * Response from YouTrack when fetching notifications.
 *
 * @param id      id of the notification
 * @param content content of the notification
 */
public record YouTrackNotificationResponse(
    String id,
    String content
) implements Serializable {
}
