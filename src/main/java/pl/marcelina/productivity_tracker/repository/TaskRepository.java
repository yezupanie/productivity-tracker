package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.Task;
import java.util.List;
import java.util.Optional;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.Goal;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUser(User user);

    Optional<Task> findByIdAndUser(Long id, User user);

    List<Task> findByGoalAndUser(Goal goal, User user);
}
