package de.dustinfeucht.jetbrainsyoutrack.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.dustinfeucht.jetbrainsyoutrack.dto.YouTrackCreateIssueRequest;
import de.dustinfeucht.jetbrainsyoutrack.dto.YouTrackCreateIssueRequest.Project;
import de.dustinfeucht.jetbrainsyoutrack.dto.YouTrackNotificationResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;
import org.springframework.stereotype.Service;

/**
 * Service to interact with the YouTrack REST-API.
 */
@Service
public class YouTrackService {

  private static final TypeToken<Set<YouTrackNotificationResponse>> TYPE_TOKEN = new TypeToken<>() {
  };

  private final HttpClient httpClient = HttpClient.newHttpClient();
  private final Gson gson = new Gson();

  /**
   * Creates a new issue in YouTrack.
   *
   * @param title       the title of the issue
   * @param description the description of the issue
   * @throws IOException          if the request fails
   * @throws InterruptedException if the request is interrupted
   */
  public void createIssue(String title, String description) throws IOException, InterruptedException {
    YouTrackCreateIssueRequest createIssueRequest = new YouTrackCreateIssueRequest(
        new Project(System.getenv("YOUTRACK_PROJECT")),
        title,
        description
    );


    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(System.getenv("YOUTRACK_URL") + "api/issues"))
        .header("Authorization", "Bearer " + System.getenv("YOUTRACK_TOKEN"))
        .header("Accept", "application/json")
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(createIssueRequest)))
        .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) {
      throw new IllegalStateException("Could not create issue");
    }
  }

  /**
   * Fetches all notifications from YouTrack.
   *
   * @return Set of notifications, unmodifiable
   * @throws IOException          if the request fails
   * @throws InterruptedException if the request is interrupted
   */
  public Set<YouTrackNotificationResponse> fetchNotifications() throws IOException, InterruptedException {
    // To be fair, I don't know if this is the best way to do this.
    //   There is no official API documentation for this endpoint?
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(System.getenv("YOUTRACK_URL") + "api/users/notifications?fields=id,content"))
        .GET()
        .header("Authorization", "Bearer " + System.getenv("YOUTRACK_TOKEN"))
        .header("Accept", "application/json")
        .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    return gson.fromJson(response.body(), TYPE_TOKEN)
        .stream()
        .map(this::convertContent)
        .collect(Collectors.toSet());
  }

  private YouTrackNotificationResponse convertContent(YouTrackNotificationResponse notification) {
    // The content is compressed with GZIP and encoded with base64.
    String content = notification.content();
    byte[] compressed = Base64.getDecoder().decode(content);
    try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed));
         ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      gis.transferTo(out);
      return new YouTrackNotificationResponse(notification.id(), out.toString());
    } catch (IOException e) {
      throw new IllegalStateException("Could not unzip notification content", e);
    }
  }
}
