package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.ActivityLog;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
}