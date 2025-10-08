package de.dustinfeucht.jetbrainsyoutrack.task;

import de.dustinfeucht.jetbrainsyoutrack.dto.YouTrackNotificationResponse;
import de.dustinfeucht.jetbrainsyoutrack.service.MessengerService;
import de.dustinfeucht.jetbrainsyoutrack.service.NotificationService;
import de.dustinfeucht.jetbrainsyoutrack.service.YouTrackService;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Fetches notifications from YouTrack.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class YouTrackFetchTask {

  private final YouTrackService youTrackService;
  private final NotificationService notificationService;
  private final MessengerService messengerService;

  // can't configure fixedRate because it has to be constant.
  @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
  public void fetchIssues() throws IOException, InterruptedException {
    log.info("Fetching notifications from YouTrack...");
    Set<YouTrackNotificationResponse> notifications = youTrackService.fetchNotifications();
    log.info("Fetched {} notifications from YouTrack", notifications.size());
    int unseenNotifications = onNotificationReceived(notifications);
    log.info("Found {} unseen notifications", unseenNotifications);
  }

  private int onNotificationReceived(Set<YouTrackNotificationResponse> notifications) {
    /*
    Theoretically, there is a race condition here.
    Possible solutions:
    - Lock the database until operations are finished (could be bad on a scale).
    - Put `messengerService.sendMessage` into a transaction with fetching and saving of entities (could lead to message spam due to retries upon failure).
    - Ignoring it and hoping that it is enough for this task.
     */
    notificationService.filterUnseenNotifications(notifications);
    notifications.forEach(messengerService::sendMessage);
    notificationService.saveAllNotifications(notifications);
    return notifications.size();
  }

}
