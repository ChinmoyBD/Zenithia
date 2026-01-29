package com.example.zenithia.service;

import com.example.zenithia.exception.ResourceNotFoundException;
import com.example.zenithia.model.Resume;
import com.example.zenithia.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.io.File;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import org.springframework.scheduling.annotation.Async;
import com.example.zenithia.model.Job;
import com.example.zenithia.service.OpenAIService;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobService jobService;

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    @Autowired
    private OpenAIService openAIService;

    public long getTotalResumes() {
        return resumeRepository.count();
    }

    public List<Resume> getRecentResumes() {
        return resumeRepository.findTop5ByOrderByUploadedAtDesc();
    }

    public String storeFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    @Async
    public void processResume(Resume resume) {
        try {
            // Extract text from PDF
            String resumeText = extractTextFromPDF(resume.getFilePath());
            
            // Get job requirements
            Job job = resume.getJob();
            String jobRequirements = formatJobRequirements(job);
            
            // Score resume using OpenAI
            double score = openAIService.scoreResume(resumeText, jobRequirements);
            
            // Update resume with score and status
            resume.setScore(score);
            resume.setStatus(score >= job.getScoringThreshold() ? "Shortlisted" : "Rejected");
            
            // Extract candidate information
            Map<String, String> candidateInfo = openAIService.extractCandidateInfo(resumeText);
            resume.setCandidateName(candidateInfo.get("name"));
            resume.setEmail(candidateInfo.get("email"));
            
            resumeRepository.save(resume);
            
            // Update job application count
            job.setApplicationCount(job.getApplicationCount() + 1);
            jobService.saveJob(job);
            
        } catch (Exception e) {
            resume.setStatus("Failed");
            resumeRepository.save(resume);
            throw new RuntimeException("Failed to process resume: " + e.getMessage());
        }
    }

    private String extractTextFromPDF(String filePath) throws IOException {
        try (PDDocument document = PDDocument.load(new File(uploadDir + "/" + filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String formatJobRequirements(Job job) {
        return String.format("""
            Job Title: %s
            Department: %s
            Required Experience: %d years
            Required Skills: %s
            Job Description: %s
            Requirements: %s
            """,
            job.getTitle(),
            job.getDepartment(),
            job.getExperienceRequired(),
            job.getSkills(),
            job.getDescription(),
            job.getRequirements()
        );
    }

    public List<Resume> getAllResumes() {
        return resumeRepository.findAll();
    }

    public Resume getResumeById(Long id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + id));
    }
} 