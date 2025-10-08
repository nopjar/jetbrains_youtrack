package de.dustinfeucht.jetbrainsyoutrack.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Entity to store notifications.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationEntity {

  @Id
  private String id;
  @Column(nullable = false, updatable = false)
  @CreationTimestamp
  private Instant createdAt;

  public NotificationEntity(String id) {
    this.id = id;
  }

}
