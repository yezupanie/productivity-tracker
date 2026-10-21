package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.User;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUser(User user);

    Optional<Task> findByIdAndUser(Long id, User user);

    List<Task> findByGoalAndUser(Goal goal, User user);
}