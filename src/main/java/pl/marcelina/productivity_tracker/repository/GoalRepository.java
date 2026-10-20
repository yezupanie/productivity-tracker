package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.Goal;
import java.util.List;
import java.util.Optional;
import pl.marcelina.productivity_tracker.entity.User;

public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByUser(User user);

    Optional<Goal> findByIdAndUser(Long id, User user);
}