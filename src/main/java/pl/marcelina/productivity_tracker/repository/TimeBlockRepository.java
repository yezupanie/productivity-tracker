package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeBlockRepository extends JpaRepository<TimeBlock, Long> {

    List<TimeBlock> findByUser(User user);

    Optional<TimeBlock> findByIdAndUser(Long id, User user);

    List<TimeBlock> findByTaskAndUser(Task task, User user);

    List<TimeBlock> findByUserAndDate(User user, LocalDate date);

    List<TimeBlock> findByUserAndDateBetween(User user, LocalDate start, LocalDate end);
}