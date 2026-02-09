package com.marco.incident.incident_management.service;

import com.marco.incident.incident_management.model.*;
import com.marco.incident.incident_management.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentHistoryService historyService;
    
    // SLA hours by priority
    private static final Map<Priority, Integer> SLA_HOURS = new HashMap<>();
    
    static {
        SLA_HOURS.put(Priority.CRITICAL, 4);
        SLA_HOURS.put(Priority.HIGH, 8);
        SLA_HOURS.put(Priority.MEDIUM, 24);
        SLA_HOURS.put(Priority.LOW, 72);
    }

    public IncidentService(IncidentRepository incidentRepository, IncidentHistoryService historyService) {
        this.incidentRepository = incidentRepository;
        this.historyService = historyService;
    }

    public Incident createIncident(Incident incident, User reporter) {
        // Calculate priority
        Priority priority = calculatePriority(incident.getImpact(), incident.getUrgency());
        incident.setPriority(priority);
        
        // Set SLA
        setSLA(incident, priority);
        
        // Set reporter
        incident.setReporter(reporter);
        
        // Save incident
        Incident savedIncident = incidentRepository.save(incident);
        
        // Record history
        historyService.recordCreation(savedIncident, reporter);
        
        return savedIncident;
    }

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    public List<Incident> getOpenIncidents() {
        return incidentRepository.findOpenIncidents();
    }

    public Optional<Incident> getIncidentById(Long id) {
        return incidentRepository.findById(id);
    }

    public List<Incident> getIncidentsByStatus(Status status) {
        return incidentRepository.findByStatus(status);
    }

    public List<Incident> getIncidentsByPriority(Priority priority) {
        return incidentRepository.findByPriority(priority);
    }

    public List<Incident> getIncidentsByAssignedUser(Long userId) {
        return incidentRepository.findByAssignedToId(userId);
    }

    public List<Incident> getIncidentsByClient(Long clientId) {
        return incidentRepository.findByClientId(clientId);
    }

    public List<Incident> getSlaBreachedIncidents() {
        return incidentRepository.findBySlaBreachedTrue();
    }

    public Incident updateIncidentStatus(Long id, Status newStatus, User performedBy) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        
        Status oldStatus = incident.getStatus();
        incident.setStatus(newStatus);
        
        // Update timestamps based on status
        if (newStatus == Status.RESOLVED && incident.getResolvedAt() == null) {
            incident.setResolvedAt(LocalDateTime.now());
        } else if (newStatus == Status.CLOSED && incident.getClosedAt() == null) {
            incident.setClosedAt(LocalDateTime.now());
        }
        
        Incident savedIncident = incidentRepository.save(incident);
        
        // Record history
        historyService.recordStatusChange(savedIncident, oldStatus, newStatus, performedBy);
        
        return savedIncident;
    }

    public Incident assignIncident(Long id, User assignee, User performedBy) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        
        User oldAssignee = incident.getAssignedTo();
        incident.setAssignedTo(assignee);
        
        Incident savedIncident = incidentRepository.save(incident);
        
        // Record history
        historyService.recordAssignment(savedIncident, oldAssignee, assignee, performedBy);
        
        return savedIncident;
    }

    public Incident updateIncident(Long id, Incident updatedIncident, User performedBy) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        
        // Track changes for history
        boolean changed = false;
        
        if (!incident.getTitle().equals(updatedIncident.getTitle())) {
            incident.setTitle(updatedIncident.getTitle());
            changed = true;
        }
        
        if (!incident.getDescription().equals(updatedIncident.getDescription())) {
            incident.setDescription(updatedIncident.getDescription());
            changed = true;
        }
        
        // Check if impact or urgency changed
        if (incident.getImpact() != updatedIncident.getImpact() || 
            incident.getUrgency() != updatedIncident.getUrgency()) {
            
            Priority oldPriority = incident.getPriority();
            incident.setImpact(updatedIncident.getImpact());
            incident.setUrgency(updatedIncident.getUrgency());
            
            // Recalculate priority
            Priority newPriority = calculatePriority(incident.getImpact(), incident.getUrgency());
            incident.setPriority(newPriority);
            
            // Update SLA if priority changed
            if (oldPriority != newPriority) {
                setSLA(incident, newPriority);
                historyService.recordPriorityChange(incident, oldPriority, newPriority, performedBy);
            }
            
            changed = true;
        }
        
        Incident savedIncident = incidentRepository.save(incident);
        
        if (changed) {
            historyService.recordUpdate(savedIncident, performedBy);
        }
        
        return savedIncident;
    }

    public void deleteIncident(Long id) {
        incidentRepository.deleteById(id);
    }

    // Check and update SLA status for all open incidents
    public void checkAndUpdateSlaStatus() {
        List<Incident> openIncidents = getOpenIncidents();
        LocalDateTime now = LocalDateTime.now();
        
        for (Incident incident : openIncidents) {
            if (incident.getSlaDeadline() != null && 
                now.isAfter(incident.getSlaDeadline()) && 
                !incident.isSlaBreached()) {
                
                incident.setSlaBreached(true);
                incidentRepository.save(incident);
            }
        }
    }

    public List<Incident> getIncidentsAtSlaRisk() {
        // Get incidents where SLA deadline is within next hour
        LocalDateTime oneHourFromNow = LocalDateTime.now().plusHours(1);
        return incidentRepository.findIncidentsAtSlaRisk(oneHourFromNow);
    }
    
    public List<Incident> searchIncidents(String searchTerm) {
        return incidentRepository.searchIncidents(searchTerm);
    }

    // Statistics methods
    public long countByPriorityAndOpen(Priority priority) {
        return incidentRepository.countByPriorityAndNotResolved(priority);
    }

    public long countSlaBreached() {
        return incidentRepository.countSlaBreached();
    }

    public Map<String, Long> getStatistics() {
        Map<String, Long> stats = new HashMap<>();
        
        stats.put("total", (long) incidentRepository.findAll().size());
        stats.put("open", (long) getOpenIncidents().size());
        stats.put("critical", countByPriorityAndOpen(Priority.CRITICAL));
        stats.put("high", countByPriorityAndOpen(Priority.HIGH));
        stats.put("medium", countByPriorityAndOpen(Priority.MEDIUM));
        stats.put("low", countByPriorityAndOpen(Priority.LOW));
        stats.put("sla_breached", countSlaBreached());
        
        return stats;
    }

    // Helper methods
    private Priority calculatePriority(Impact impact, Urgency urgency) {
        if (impact == null || urgency == null) {
            return Priority.LOW;
        }
        
        if (impact == Impact.HIGH && urgency == Urgency.HIGH) {
            return Priority.CRITICAL;
        }
        if (impact == Impact.HIGH || urgency == Urgency.HIGH) {
            return Priority.HIGH;
        }
        if (impact == Impact.MEDIUM || urgency == Urgency.MEDIUM) {
            return Priority.MEDIUM;
        }
        return Priority.LOW;
    }

    private void setSLA(Incident incident, Priority priority) {
        Integer slaHours = SLA_HOURS.get(priority);
        incident.setSlaHours(slaHours);
        incident.setSlaDeadline(LocalDateTime.now().plusHours(slaHours));
    }
}