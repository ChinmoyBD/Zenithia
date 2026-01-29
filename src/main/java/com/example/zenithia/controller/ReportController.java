package com.example.zenithia.controller;

import com.example.zenithia.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping
    public String showReports(Model model) {
        model.addAttribute("jobStats", reportService.getJobStatistics());
        model.addAttribute("resumeStats", reportService.getResumeStatistics());
        return "reports/index";
    }

    @GetMapping("/generate")
    public String generateReport(@RequestParam String type, 
                               @RequestParam(required = false) String format) {
        return "redirect:/reports/download/" + reportService.generateReport(type, format);
    }
} 