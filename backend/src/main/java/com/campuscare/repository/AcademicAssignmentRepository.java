package com.campuscare.repository;
import com.campuscare.entity.AcademicAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AcademicAssignmentRepository extends JpaRepository<AcademicAssignment, Long> {
    List<AcademicAssignment> findBySubjectIdInOrderByDueDateAsc(List<Long> subjectIds);
    List<AcademicAssignment> findAllByOrderByDueDateAsc();
}
