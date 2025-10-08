package de.dustinfeucht.jetbrainsyoutrack.dto;

import java.io.Serializable;

/**
 * Request to create an issue in YouTrack.
 *
 * @param project     the id of the project to create the issue in
 * @param summary     the summary of the issue
 * @param description the description of the issue
 */
public record YouTrackCreateIssueRequest(
    Project project,
    String summary,
    String description
) implements Serializable {

  public record Project(String id) implements Serializable {
  }

}
