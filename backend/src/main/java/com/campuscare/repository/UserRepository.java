package com.campuscare.repository;
import com.campuscare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByRoleNameOrderByFullNameAsc(String roleName);
    long countByRoleName(String roleName);
    List<User> findByIsActiveTrueOrderByFullNameAsc();
}
