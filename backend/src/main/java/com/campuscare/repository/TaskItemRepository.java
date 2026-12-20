package com.campuscare.repository;
import com.campuscare.entity.TaskItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TaskItemRepository extends JpaRepository<TaskItem, Long> {
    List<TaskItem> findByUserIdOrderByIsCompletedAscDueDateAsc(Long userId);
}
