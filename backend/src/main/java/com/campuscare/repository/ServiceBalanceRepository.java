package com.campuscare.repository;
import com.campuscare.entity.ServiceBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ServiceBalanceRepository extends JpaRepository<ServiceBalance, Long> {
    List<ServiceBalance> findByStudentUserIdOrderByCreatedAtDesc(Long studentUserId);
}
