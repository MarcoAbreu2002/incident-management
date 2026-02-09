package com.marco.incident.incident_management.controller;

import com.marco.incident.incident_management.model.*;
import com.marco.incident.incident_management.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/")
public class IncidentController {

    private final IncidentService incidentService;
    private final UserService userService;
    private final ClientService clientService;
    private final CommentService commentService;
    private final IncidentHistoryService historyService;

    public IncidentController(IncidentService incidentService, 
                             UserService userService,
                             ClientService clientService,
                             CommentService commentService,
                             IncidentHistoryService historyService) {
        this.incidentService = incidentService;
        this.userService = userService;
        this.clientService = clientService;
        this.commentService = commentService;
        this.historyService = historyService;
    }

    // Main incident list page
    @GetMapping("/incidents")
    public String listIncidents(@RequestParam(required = false) String search,
                               Model model, 
                               HttpSession session) {
        // Check if user is logged in (simple session check)
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        List<Incident> incidents;
        
        if (search != null && !search.trim().isEmpty()) {
            incidents = incidentService.searchIncidents(search);
            model.addAttribute("searchTerm", search);
        } else {
            incidents = incidentService.getAllIncidents();
        }
        
        model.addAttribute("incidents", incidents);
        model.addAttribute("statistics", incidentService.getStatistics());
        model.addAttribute("currentUser", currentUser);
        
        return "incident-list";
    }
    
    // SLA Risk filter
    @GetMapping("/sla-risk")
    public String slaRiskIncidents(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("incidents", incidentService.getIncidentsAtSlaRisk());
        model.addAttribute("statistics", incidentService.getStatistics());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("slaRisk", true);
        
        return "incident-list";
    }

    // Show form to create new incident
    @GetMapping("/new")
    public String showCreateForm(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("incident", new Incident());
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("users", userService.getActiveUsers());
        
        return "incident-form";
    }

    // Save new incident
    @PostMapping("/save")
    public String saveIncident(@Valid @ModelAttribute Incident incident, 
                              BindingResult result,
                              HttpSession session,
                              Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.getAllClients());
            model.addAttribute("users", userService.getActiveUsers());
            return "incident-form";
        }
        
        // Set default values if not provided
        if (incident.getImpact() == null) {
            incident.setImpact(Impact.LOW);
        }
        if (incident.getUrgency() == null) {
            incident.setUrgency(Urgency.LOW);
        }
        
        incidentService.createIncident(incident, currentUser);
        
        return "redirect:/";
    }

    // View incident details
    @GetMapping("/incident/{id}")
    public String viewIncident(@PathVariable Long id, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Incident incident = incidentService.getIncidentById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        
        model.addAttribute("incident", incident);
        model.addAttribute("comments", incident.getComments());
        model.addAttribute("history", historyService.getHistoryForIncident(id));
        model.addAttribute("users", userService.getActiveUsers());
        model.addAttribute("currentUser", currentUser);
        
        return "incident-detail";
    }

    // Show edit form
    @GetMapping("/incident/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Incident incident = incidentService.getIncidentById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        
        // Check permissions: Manager can edit all, Operator only their own
        if (currentUser.getRole() != Role.MANAGER && 
            (incident.getReporter() == null || !incident.getReporter().getId().equals(currentUser.getId()))) {
            return "redirect:/incident/" + id + "?error=unauthorized";
        }
        
        model.addAttribute("incident", incident);
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("users", userService.getActiveUsers());
        model.addAttribute("currentUser", currentUser);
        
        return "incident-form";
    }

    // Update incident
    @PostMapping("/incident/{id}/update")
    public String updateIncident(@PathVariable Long id,
                                @Valid @ModelAttribute Incident incident,
                                BindingResult result,
                                HttpSession session,
                                Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.getAllClients());
            model.addAttribute("users", userService.getActiveUsers());
            return "incident-form";
        }
        
        incidentService.updateIncident(id, incident, currentUser);
        
        return "redirect:/incident/" + id;
    }

    // Update incident status
    @PostMapping("/incident/{id}/status")
    public String updateStatus(@PathVariable Long id,
                              @RequestParam Status status,
                              HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        incidentService.updateIncidentStatus(id, status, currentUser);
        
        return "redirect:/incident/" + id;
    }

    // Assign incident
    @PostMapping("/incident/{id}/assign")
    public String assignIncident(@PathVariable Long id,
                                @RequestParam Long userId,
                                HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        User assignee = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        incidentService.assignIncident(id, assignee, currentUser);
        
        return "redirect:/incident/" + id;
    }

    // Add comment
    @PostMapping("/incident/{id}/comment")
    public String addComment(@PathVariable Long id,
                            @RequestParam String text,
                            @RequestParam(defaultValue = "false") boolean visibleToClient,
                            HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        commentService.addComment(id, text, visibleToClient, currentUser);
        
        return "redirect:/incident/" + id;
    }

    // Delete incident
    @PostMapping("/incident/{id}/delete")
    public String deleteIncident(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Only managers can delete
        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/incident/" + id + "?error=unauthorized";
        }
        
        incidentService.deleteIncident(id);
        
        return "redirect:/incidents";
    }

    // Escalate incident (increase priority)
    @PostMapping("/incident/{id}/escalate")
    public String escalateIncident(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        Incident incident = incidentService.getIncidentById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        // Escalate priority
        Priority oldPriority = incident.getPriority();
        Priority newPriority = escalatePriority(oldPriority);
        
        incident.setPriority(newPriority);
        
        // Update incident with new priority (this will recalculate SLA)
        incidentService.updateIncident(id, incident, currentUser);
        
        // Record escalation
        historyService.recordEscalation(incident, currentUser);

        return "redirect:/incident/" + id + "?message=Incident escalated to " + newPriority;
    }

    // Helper method to escalate priority
    private Priority escalatePriority(Priority current) {
        switch (current) {
            case LOW:
                return Priority.MEDIUM;
            case MEDIUM:
                return Priority.HIGH;
            case HIGH:
            case CRITICAL:
            default:
                return Priority.CRITICAL;
        }
    }


    // Filter by status
    @GetMapping("/filter/status/{status}")
    public String filterByStatus(@PathVariable Status status, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("incidents", incidentService.getIncidentsByStatus(status));
        model.addAttribute("statistics", incidentService.getStatistics());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("filterStatus", status);
        
        return "incident-list";
    }

    // Filter by priority
    @GetMapping("/filter/priority/{priority}")
    public String filterByPriority(@PathVariable Priority priority, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("incidents", incidentService.getIncidentsByPriority(priority));
        model.addAttribute("statistics", incidentService.getStatistics());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("filterPriority", priority);
        
        return "incident-list";
    }
}