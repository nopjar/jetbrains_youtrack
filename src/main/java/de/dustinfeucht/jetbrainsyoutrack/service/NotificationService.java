package de.dustinfeucht.jetbrainsyoutrack.service;

import de.dustinfeucht.jetbrainsyoutrack.domain.NotificationEntity;
import de.dustinfeucht.jetbrainsyoutrack.dto.YouTrackNotificationResponse;
import de.dustinfeucht.jetbrainsyoutrack.repository.NotificationRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service to manage notifications.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

  private final NotificationRepository notificationRepository;

  /**
   * Filters out notifications that have already been seen.
   *
   * <p>A notification is considered as seen if it has been saved in the database.
   *
   * @param notifications the notifications to filter
   * @return the filtered notifications
   */
  @Transactional
  public void filterUnseenNotifications(Set<YouTrackNotificationResponse> notifications) {
    if (notifications.isEmpty()) {
      return;
    }
    Set<String> ids = notifications.stream()
        .map(YouTrackNotificationResponse::id)
        .collect(Collectors.toSet());

    Set<String> exists = notificationRepository.findExistingIds(ids);
    notifications.removeIf(n -> exists.contains(n.id()));
  }

  /**
   * Saves all notifications.
   *
   * @param notifications the notifications to save
   */
  @Transactional
  public void saveAllNotifications(Set<YouTrackNotificationResponse> notifications) {
    List<NotificationEntity> entities = notifications.stream()
        .map(response -> new NotificationEntity(response.id()))
        .toList();

    notificationRepository.saveAll(entities);
  }

}
