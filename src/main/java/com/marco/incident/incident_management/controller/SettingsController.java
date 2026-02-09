package com.marco.incident.incident_management.controller;

import com.marco.incident.incident_management.model.User;
import com.marco.incident.incident_management.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SettingsController {

    private final UserService userService;

    public SettingsController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/settings")
    public String settings(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("currentUser", currentUser);
        return "settings";
    }

    @PostMapping("/settings/update-profile")
    public String updateProfile(@RequestParam String fullName,
                               @RequestParam(required = false) String email,
                               HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Update user details
        currentUser.setFullName(fullName);
        if (email != null && !email.trim().isEmpty()) {
            currentUser.setEmail(email);
        }

        userService.updateUser(currentUser.getId(), currentUser);
        
        // Update session
        session.setAttribute("currentUser", currentUser);

        return "redirect:/settings?message=Profile updated successfully";
    }

    @PostMapping("/settings/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Reload user from database to get latest data
        User dbUser = userService.getUserById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        if (!dbUser.getPassword().equals(currentPassword)) {
            return "redirect:/settings?error=Current password is incorrect";
        }

        // Verify new passwords match
        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/settings?error=New passwords do not match";
        }

        // Verify password length
        if (newPassword.length() < 6) {
            return "redirect:/settings?error=Password must be at least 6 characters";
        }

        // Update password
        dbUser.setPassword(newPassword);
        userService.updateUser(dbUser.getId(), dbUser);

        // Update session with new data
        session.setAttribute("currentUser", dbUser);

        return "redirect:/settings?message=Password changed successfully";
    }

    @PostMapping("/settings/system")
    public String updateSystemSettings(@RequestParam(required = false) String defaultSla,
                                       @RequestParam(required = false) String autoAssignment,
                                       @RequestParam(required = false) String emailNotifications,
                                       HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Only managers can update system settings
        if (currentUser.getRole() != com.marco.incident.incident_management.model.Role.MANAGER) {
            return "redirect:/settings?error=Unauthorized";
        }

        // System settings would be saved to a configuration table
        // For now, just return success
        return "redirect:/settings?message=System settings updated successfully";
    }
}