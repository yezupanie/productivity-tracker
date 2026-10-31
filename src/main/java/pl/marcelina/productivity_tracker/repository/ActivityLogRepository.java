package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findByUser(User user);

    Optional<ActivityLog> findByIdAndUser(Long id, User user);

    List<ActivityLog> findByUserAndDate(User user, LocalDate date);

    List<ActivityLog> findByUserAndDateBetween(User user, LocalDate start, LocalDate end);

    List<ActivityLog> findByUserAndTask_Goal(User user, Goal goal);
}