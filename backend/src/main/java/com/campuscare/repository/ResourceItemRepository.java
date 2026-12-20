package com.campuscare.repository;
import com.campuscare.entity.ResourceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ResourceItemRepository extends JpaRepository<ResourceItem, Long> {
    List<ResourceItem> findAllByOrderByCreatedAtDesc();
}
