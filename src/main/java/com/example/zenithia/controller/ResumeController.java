package com.example.zenithia.controller;

import com.example.zenithia.model.Job;
import com.example.zenithia.model.Resume;
import com.example.zenithia.repository.ResumeRepository;
import com.example.zenithia.service.JobService;
import com.example.zenithia.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/resumes")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private JobService jobService;

    @Autowired
    private ResumeRepository resumeRepository;

    @GetMapping
    public String listResumes(Model model) {
        model.addAttribute("resumes", resumeService.getAllResumes());
        model.addAttribute("jobs", jobService.getAllJobs());
        return "resumes/list";
    }

    @GetMapping("/upload")
    public String showUploadForm(Model model) {
        model.addAttribute("jobs", jobService.getAllJobs());
        return "resumes/upload";
    }

    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("files") MultipartFile[] files,
                                 @RequestParam("jobId") Long jobId,
                                 RedirectAttributes redirectAttributes) {
        try {
            Job job = jobService.getJobById(jobId);
            int processedCount = 0;

            for (MultipartFile file : files) {
                if (!file.getContentType().equals("application/pdf")) {
                    continue;
                }

                Resume resume = new Resume();
                resume.setJob(job);
                resume.setFilePath(resumeService.storeFile(file));
                resume.setStatus("Pending");
                resume = resumeRepository.save(resume);

                // Trigger async processing
                resumeService.processResume(resume);
                processedCount++;
            }

            redirectAttributes.addFlashAttribute("message", 
                String.format("%d resumes uploaded and are being processed!", processedCount));
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error uploading resumes: " + e.getMessage());
        }
        return "redirect:/resumes";
    }
} 