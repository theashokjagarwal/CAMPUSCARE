package com.campuscare.repository;
import com.campuscare.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByComplaintId(Long complaintId);
    List<Feedback> findAllByOrderByCreatedAtDesc();
}
