package com.example.zenithia.controller;

import com.example.zenithia.model.User;
import com.example.zenithia.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @ExceptionHandler(Exception.class)
    public String handleError(Exception ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());
        return "redirect:/dashboard";
    }

    @GetMapping("/profile")
    public String showProfile(Model model, Authentication authentication) {
        try {
            User user = userService.findByEmail(authentication.getName());
            model.addAttribute("user", user);
            return "account/profile";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading profile: " + e.getMessage());
            return "error/error";
        }
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute User updatedUser, 
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.findByEmail(authentication.getName());
            updatedUser.setId(currentUser.getId());
            updatedUser.setEmail(currentUser.getEmail());
            updatedUser.setPassword(currentUser.getPassword());
            updatedUser.setRole(currentUser.getRole());
            updatedUser.setCreatedAt(currentUser.getCreatedAt());
            
            userService.updateUser(updatedUser);
            redirectAttributes.addFlashAttribute("message", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
        }
        return "redirect:/account/profile";
    }

    @GetMapping("/settings")
    public String showSettings(Model model, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        model.addAttribute("user", user);
        return "account/settings";
    }

    @PostMapping("/settings/password")
    public String updatePassword(@RequestParam String currentPassword,
                               @RequestParam String newPassword,
                               @RequestParam String confirmPassword,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByEmail(authentication.getName());
            
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
            
            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException("New passwords do not match");
            }
            
            user.setPassword(passwordEncoder.encode(newPassword));
            userService.updateUser(user);
            
            redirectAttributes.addFlashAttribute("message", "Password updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating password: " + e.getMessage());
        }
        return "redirect:/account/settings";
    }

    @PostMapping("/settings/notifications")
    public String updateNotifications(@ModelAttribute User updatedUser,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userService.findByEmail(authentication.getName());
            currentUser.setEmailNotifications(updatedUser.isEmailNotifications());
            currentUser.setApplicationAlerts(updatedUser.isApplicationAlerts());
            
            userService.updateUser(currentUser);
            redirectAttributes.addFlashAttribute("message", "Notification settings updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating notifications: " + e.getMessage());
        }
        return "redirect:/account/settings";
    }
} 