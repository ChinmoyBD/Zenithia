package com.example.zenithia.repository;

import com.example.zenithia.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findTop5ByOrderByUploadedAtDesc();
    List<Resume> findByJobId(Long jobId);
} 