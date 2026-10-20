package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import java.util.List;
import java.util.Optional;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.Task;

public interface TimeBlockRepository extends JpaRepository<TimeBlock, Long> {
    List<TimeBlock> findByUser(User user);

    Optional<TimeBlock> findByIdAndUser(Long id, User user);

    List<TimeBlock> findByTaskAndUser(Task task, User user);
}
