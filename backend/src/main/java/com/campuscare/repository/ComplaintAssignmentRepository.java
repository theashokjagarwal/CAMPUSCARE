package com.campuscare.repository;
import com.campuscare.entity.ComplaintAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment, Long> {
    List<ComplaintAssignment> findByTeacherIdAndIsActiveTrueOrderByAssignedAtDesc(Long teacherId);
    List<ComplaintAssignment> findByComplaintIdAndIsActiveTrue(Long complaintId);
    Optional<ComplaintAssignment> findFirstByComplaintIdAndIsActiveTrueOrderByAssignedAtDesc(Long complaintId);
    boolean existsByComplaintIdAndTeacherIdAndIsActiveTrue(Long complaintId, Long teacherId);
}
