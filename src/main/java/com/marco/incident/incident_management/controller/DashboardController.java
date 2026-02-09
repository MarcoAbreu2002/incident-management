package com.marco.incident.incident_management.controller;

import com.marco.incident.incident_management.model.Incident;
import com.marco.incident.incident_management.model.Status;
import com.marco.incident.incident_management.model.User;
import com.marco.incident.incident_management.service.IncidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class DashboardController {

    private final IncidentService incidentService;

    public DashboardController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping("/")
    public String redirectToDashboard() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Get statistics
        Map<String, Long> stats = incidentService.getStatistics();
        
        // Calculate SLA compliance
        long total = stats.get("total");
        long breached = stats.get("sla_breached");
        int slaCompliance = total > 0 ? (int)((total - breached) * 100 / total) : 100;
        
        // Get recent incidents (last 5)
        List<Incident> incidents = incidentService.getAllIncidents();
        List<Incident> recentIncidents = incidents.size() > 5 ? 
            incidents.subList(0, 5) : incidents;
        
        // Generate trend data (last 7 days)
        List<Map<String, Object>> trendData = generateTrendData();
        
        // Get status counts
        Map<String, Long> statusCounts = new HashMap<>();
        statusCounts.put("OPEN", (long) incidentService.getIncidentsByStatus(Status.OPEN).size());
        statusCounts.put("IN_PROGRESS", (long) incidentService.getIncidentsByStatus(Status.IN_PROGRESS).size());
        statusCounts.put("RESOLVED", (long) incidentService.getIncidentsByStatus(Status.RESOLVED).size());
        statusCounts.put("CLOSED", (long) incidentService.getIncidentsByStatus(Status.CLOSED).size());
        
        model.addAttribute("statistics", stats);
        model.addAttribute("slaCompliance", slaCompliance + "%");
        model.addAttribute("avgResolutionTime", "4.2h"); // Mock data
        model.addAttribute("recentIncidents", recentIncidents);
        model.addAttribute("trendData", trendData);
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("currentUser", currentUser);
        
        return "dashboard";
    }
    
    private List<Map<String, Object>> generateTrendData() {
        // Generate mock trend data for last 7 days
        List<Map<String, Object>> data = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = 6; i >= 0; i--) {
            Map<String, Object> day = new HashMap<>();
            LocalDateTime date = now.minusDays(i);
            day.put("date", date.format(DateTimeFormatter.ofPattern("dd/MM")));
            day.put("count", (int)(Math.random() * 5) + 1); // Random 1-5
            data.add(day);
        }
        
        return data;
    }
}