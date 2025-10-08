package de.dustinfeucht.jetbrainsyoutrack.repository;

import de.dustinfeucht.jetbrainsyoutrack.domain.NotificationEntity;
import java.util.Set;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository to access notifications.
 */
@Repository
public interface NotificationRepository extends CrudRepository<NotificationEntity, String> {

  /**
   * Returns the IDs that already exist in the database.
   *
   * @param ids the IDs to check
   * @return the IDs that already exist
   */
  @Query("SELECT n.id FROM NotificationEntity n WHERE n.id IN :ids")
  Set<String> findExistingIds(@Param("ids") Set<String> ids);

}
