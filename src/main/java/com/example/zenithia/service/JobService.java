package com.example.zenithia.service;

import com.example.zenithia.exception.ResourceNotFoundException;
import com.example.zenithia.model.Job;
import com.example.zenithia.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Arrays;

@Service
public class JobService {
    
    @Autowired
    private JobRepository jobRepository;
    
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }
    
    public Job saveJob(Job job) {
        if (job.getId() == null) {
            job.setStatus("Active");
            job.setApplicationCount(0);
        }
        return jobRepository.save(job);
    }
    
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }
    
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job not found with id: " + id);
        }
        jobRepository.deleteById(id);
    }
    
    public List<Job> searchJobs(String title, String department, String status) {
        if (title != null && !title.isEmpty()) {
            return jobRepository.findByTitleContainingIgnoreCase(title);
        } else if (department != null && !department.isEmpty() && status != null && !status.isEmpty()) {
            return jobRepository.findByDepartmentAndStatus(department, status);
        } else if (department != null && !department.isEmpty()) {
            return jobRepository.findByDepartment(department);
        } else if (status != null && !status.isEmpty()) {
            return jobRepository.findByStatus(status);
        }
        return getAllJobs();
    }

    public List<String> getAllDepartments() {
        return Arrays.asList("IT", "HR", "Finance", "Marketing", "Sales", "Operations");
    }

    public long getTotalJobs() {
        return jobRepository.count();
    }

    public long getActiveJobs() {
        return jobRepository.countByStatus("Active");
    }

    public List<Job> getRecentJobs() {
        return jobRepository.findTop5ByOrderByCreatedAtDesc();
    }
} 