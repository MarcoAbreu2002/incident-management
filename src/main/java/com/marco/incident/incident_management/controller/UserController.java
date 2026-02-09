package com.marco.incident.incident_management.controller;

import com.marco.incident.incident_management.model.Role;
import com.marco.incident.incident_management.model.User;
import com.marco.incident.incident_management.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // List all users (managers only)
    @GetMapping
    public String listUsers(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Only managers can access user management
        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/?error=unauthorized";
        }

        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("currentUser", currentUser);
        return "user-management";
    }

    // Show create user form
    @GetMapping("/new")
    public String showCreateForm(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/?error=unauthorized";
        }

        model.addAttribute("user", new User());
        return "user-form";
    }

    // Create new user
    @PostMapping("/create")
    public String createUser(@Valid @ModelAttribute User user,
                            BindingResult result,
                            HttpSession session,
                            Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/?error=unauthorized";
        }

        if (result.hasErrors()) {
            return "user-form";
        }

        // Check if username already exists
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already exists");
            return "user-form";
        }

        userService.createUser(user);
        return "redirect:/users?message=User created successfully";
    }

    // Show edit user form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/?error=unauthorized";
        }

        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        return "user-form";
    }

    // Update user
    @PostMapping("/{id}/update")
    public String updateUser(@PathVariable Long id,
                            @Valid @ModelAttribute User user,
                            BindingResult result,
                            HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/?error=unauthorized";
        }

        if (result.hasErrors()) {
            return "user-form";
        }

        userService.updateUser(id, user);
        return "redirect:/users?message=User updated successfully";
    }

    // Toggle user active status
    @PostMapping("/{id}/toggle")
    public String toggleUserStatus(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/?error=unauthorized";
        }

        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(!user.isActive());
        userService.updateUser(id, user);

        return "redirect:/users?message=User status updated";
    }
}