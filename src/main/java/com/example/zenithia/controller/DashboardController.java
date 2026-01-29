package com.example.zenithia.controller;

import com.example.zenithia.service.JobService;
import com.example.zenithia.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private JobService jobService;

    @Autowired
    private ResumeService resumeService;

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("totalJobs", jobService.getTotalJobs());
        model.addAttribute("activeJobs", jobService.getActiveJobs());
        model.addAttribute("totalResumes", resumeService.getTotalResumes());
        model.addAttribute("recentResumes", resumeService.getRecentResumes());
        model.addAttribute("recentJobs", jobService.getRecentJobs());
        return "dashboard";
    }
} 