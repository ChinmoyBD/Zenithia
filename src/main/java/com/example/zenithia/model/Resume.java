package com.example.zenithia.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resumes")
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String candidateName;
    private String email;
    private String filePath;
    private double score;
    private String status;
    private LocalDateTime uploadedAt;
    
    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        status = "Pending";
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public String getEmail() {
        return email;
    }

    public String getFilePath() {
        return filePath;
    }

    public double getScore() {
        return score;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public Job getJob() {
        return job;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public void setJob(Job job) {
        this.job = job;
    }
} 