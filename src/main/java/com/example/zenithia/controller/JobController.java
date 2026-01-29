package com.example.zenithia.controller;

import com.example.zenithia.model.Job;
import com.example.zenithia.service.JobService;
import com.example.zenithia.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    @GetMapping
    public String listJobs(Model model, 
                          @RequestParam(required = false) String title,
                          @RequestParam(required = false) String department,
                          @RequestParam(required = false) String status) {
        model.addAttribute("jobs", jobService.searchJobs(title, department, status));
        model.addAttribute("departments", jobService.getAllDepartments());
        model.addAttribute("searchTitle", title);
        model.addAttribute("searchDepartment", department);
        model.addAttribute("searchStatus", status);
        return "jobs/list";
    }

    @GetMapping("/new")
    public String showJobForm(Model model) {
        model.addAttribute("job", new Job());
        model.addAttribute("departments", jobService.getAllDepartments());
        return "jobs/form";
    }

    @GetMapping("/{id}")
    public String viewJob(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("job", jobService.getJobById(id));
            return "jobs/view";
        } catch (Exception e) {
            model.addAttribute("error", "Job not found: " + e.getMessage());
            return "redirect:/jobs";
        }
    }

    @GetMapping("/{id}/edit")
    public String editJob(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("job", jobService.getJobById(id));
            model.addAttribute("departments", jobService.getAllDepartments());
            return "jobs/form";
        } catch (Exception e) {
            model.addAttribute("error", "Job not found: " + e.getMessage());
            return "redirect:/jobs";
        }
    }

    @PostMapping("/save")
    public String saveJob(@ModelAttribute Job job, RedirectAttributes redirectAttributes) {
        try {
            jobService.saveJob(job);
            redirectAttributes.addFlashAttribute("message", 
                job.getId() == null ? "Job posted successfully!" : "Job updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error saving job: " + e.getMessage());
        }
        return "redirect:/jobs";
    }

    @PostMapping("/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Job job = jobService.getJobById(id);
            jobService.deleteJob(id);
            redirectAttributes.addFlashAttribute("message", 
                "Job '" + job.getTitle() + "' was deleted successfully!");
            return "redirect:/jobs";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/jobs";
        }
    }
} 