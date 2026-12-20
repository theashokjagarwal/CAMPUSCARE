package com.campuscare.repository;
import com.campuscare.entity.CampusEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CampusEventRepository extends JpaRepository<CampusEvent, Long> {
    List<CampusEvent> findAllByOrderByStartAtAsc();
}
