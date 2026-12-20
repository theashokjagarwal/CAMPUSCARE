package com.campuscare.repository;
import com.campuscare.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Complaint> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId);
    List<Complaint> findAllByOrderByCreatedAtDesc();
    List<Complaint> findByStatusNotInAndDueAtBeforeAndIsEscalatedFalse(List<String> excludedStatuses, Instant now);
    long countByStatusIn(List<String> statuses);
}
