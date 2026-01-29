package com.example.zenithia.repository;

import com.example.zenithia.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByDepartmentAndStatus(String department, String status);
    List<Job> findByTitleContainingIgnoreCase(String title);
    List<Job> findByDepartment(String department);
    List<Job> findByStatus(String status);
    
    // Add these new methods
    long countByStatus(String status);
    List<Job> findTop5ByOrderByCreatedAtDesc();
} 