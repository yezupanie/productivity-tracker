package pl.marcelina.productivity_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.marcelina.productivity_tracker.entity.TimeBlock;

public interface TimeBlockRepository extends JpaRepository<TimeBlock, Long> {
}