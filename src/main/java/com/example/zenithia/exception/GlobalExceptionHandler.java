package com.example.zenithia.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFoundException(
            ResourceNotFoundException ex, 
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {
        
        // Skip handling for job-related operations
        if (request.getRequestURI().startsWith("/jobs")) {
            return null;
        }
        
        redirectAttributes.addFlashAttribute("error", ex.getMessage());
        return "redirect:/dashboard";
    }

    @ExceptionHandler(Exception.class)
    public String handleGlobalException(
            Exception ex, 
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {
        
        // Skip handling for job-related operations
        if (request.getRequestURI().startsWith("/jobs")) {
            return null;
        }
        
        redirectAttributes.addFlashAttribute("error", 
            "An unexpected error occurred: " + ex.getMessage());
        return "redirect:/dashboard";
    }
} 