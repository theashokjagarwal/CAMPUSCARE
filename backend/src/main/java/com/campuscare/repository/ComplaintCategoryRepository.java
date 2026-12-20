package com.campuscare.repository;
import com.campuscare.entity.ComplaintCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {
    List<ComplaintCategory> findByIsActiveTrueOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
