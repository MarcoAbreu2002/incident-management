package com.marco.incident.incident_management.controller;

import com.marco.incident.incident_management.model.Incident;
import com.marco.incident.incident_management.model.Status;
import com.marco.incident.incident_management.model.User;
import com.marco.incident.incident_management.service.IncidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ReportsController {

    private final IncidentService incidentService;

    public ReportsController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping("/reports")
    public String reports(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Get statistics
        Map<String, Long> stats = incidentService.getStatistics();
        
        // Get status counts
        Map<String, Long> statusCounts = new HashMap<>();
        statusCounts.put("OPEN", (long) incidentService.getIncidentsByStatus(Status.OPEN).size());
        statusCounts.put("IN_PROGRESS", (long) incidentService.getIncidentsByStatus(Status.IN_PROGRESS).size());
        statusCounts.put("RESOLVED", (long) incidentService.getIncidentsByStatus(Status.RESOLVED).size());
        statusCounts.put("CLOSED", (long) incidentService.getIncidentsByStatus(Status.CLOSED).size());
        
        // Calculate resolved count
        long resolvedCount = statusCounts.get("RESOLVED") + statusCounts.get("CLOSED");
        
        // Calculate SLA compliance
        long total = stats.get("total");
        long breached = stats.get("sla_breached");
        String slaCompliance = total > 0 ? ((total - breached) * 100 / total) + "%" : "100%";
        
        // Calculate percentages
        if (total > 0) {
            model.addAttribute("criticalPercentage", (stats.get("critical") * 100 / total) + "%");
            model.addAttribute("highPercentage", (stats.get("high") * 100 / total) + "%");
            model.addAttribute("mediumPercentage", (stats.get("medium") * 100 / total) + "%");
            model.addAttribute("lowPercentage", (stats.get("low") * 100 / total) + "%");
            
            model.addAttribute("openPercentage", (statusCounts.get("OPEN") * 100 / total) + "%");
            model.addAttribute("inProgressPercentage", (statusCounts.get("IN_PROGRESS") * 100 / total) + "%");
            model.addAttribute("resolvedPercentage", (statusCounts.get("RESOLVED") * 100 / total) + "%");
            model.addAttribute("closedPercentage", (statusCounts.get("CLOSED") * 100 / total) + "%");
        } else {
            model.addAttribute("criticalPercentage", "0%");
            model.addAttribute("highPercentage", "0%");
            model.addAttribute("mediumPercentage", "0%");
            model.addAttribute("lowPercentage", "0%");
            model.addAttribute("openPercentage", "0%");
            model.addAttribute("inProgressPercentage", "0%");
            model.addAttribute("resolvedPercentage", "0%");
            model.addAttribute("closedPercentage", "0%");
        }
        
        model.addAttribute("statistics", stats);
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("resolvedCount", resolvedCount);
        model.addAttribute("slaCompliance", slaCompliance);
        model.addAttribute("currentUser", currentUser);
        
        return "reports";
    }
}