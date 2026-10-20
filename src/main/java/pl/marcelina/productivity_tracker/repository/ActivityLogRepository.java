package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import java.util.List;
import java.util.Optional;
import pl.marcelina.productivity_tracker.entity.User;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByUser(User user);

    Optional<ActivityLog> findByIdAndUser(Long id, User user);
}