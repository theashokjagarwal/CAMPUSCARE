package com.campuscare.repository;
import com.campuscare.entity.FacultyProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface FacultyProfileRepository extends JpaRepository<FacultyProfile, Long> {
    Optional<FacultyProfile> findByUserId(Long userId);
    boolean existsByEmployeeIdIgnoreCase(String employeeId);
}
