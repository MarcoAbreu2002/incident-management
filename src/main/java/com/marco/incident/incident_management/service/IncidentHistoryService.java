package com.marco.incident.incident_management.service;

import com.marco.incident.incident_management.model.*;
import com.marco.incident.incident_management.repository.IncidentHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class IncidentHistoryService {

    private final IncidentHistoryRepository historyRepository;

    public IncidentHistoryService(IncidentHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void recordCreation(Incident incident, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.CREATED);
        history.setIncident(incident);
        history.setPerformedBy(user);
        history.setNewValue("Incident created with priority: " + incident.getPriority());
        historyRepository.save(history);
    }

    public void recordUpdate(Incident incident, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.UPDATED);
        history.setIncident(incident);
        history.setPerformedBy(user);
        history.setNewValue("Incident details updated");
        historyRepository.save(history);
    }

    public void recordStatusChange(Incident incident, Status oldStatus, Status newStatus, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.STATUS_CHANGED);
        history.setFieldChanged("status");
        history.setOldValue(oldStatus != null ? oldStatus.toString() : null);
        history.setNewValue(newStatus.toString());
        history.setIncident(incident);
        history.setPerformedBy(user);
        historyRepository.save(history);
        
        // Record special actions for resolved/closed
        if (newStatus == Status.RESOLVED) {
            recordResolution(incident, user);
        } else if (newStatus == Status.CLOSED) {
            recordClosure(incident, user);
        }
    }

    public void recordAssignment(Incident incident, User oldAssignee, User newAssignee, User performedBy) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.ASSIGNED);
        history.setFieldChanged("assignedTo");
        history.setOldValue(oldAssignee != null ? oldAssignee.getFullName() : "Unassigned");
        history.setNewValue(newAssignee != null ? newAssignee.getFullName() : "Unassigned");
        history.setIncident(incident);
        history.setPerformedBy(performedBy);
        historyRepository.save(history);
    }

    public void recordPriorityChange(Incident incident, Priority oldPriority, Priority newPriority, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.PRIORITY_CHANGED);
        history.setFieldChanged("priority");
        history.setOldValue(oldPriority.toString());
        history.setNewValue(newPriority.toString());
        history.setIncident(incident);
        history.setPerformedBy(user);
        historyRepository.save(history);
    }

    public void recordCommentAdded(Incident incident, User user, boolean visibleToClient) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.COMMENT_ADDED);
        history.setIncident(incident);
        history.setPerformedBy(user);
        history.setNewValue(visibleToClient ? "Client-visible comment added" : "Internal comment added");
        historyRepository.save(history);
    }

    public void recordResolution(Incident incident, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.RESOLVED);
        history.setIncident(incident);
        history.setPerformedBy(user);
        history.setNewValue("Incident marked as resolved");
        historyRepository.save(history);
    }

    public void recordClosure(Incident incident, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.CLOSED);
        history.setIncident(incident);
        history.setPerformedBy(user);
        history.setNewValue("Incident closed");
        historyRepository.save(history);
    }

    public void recordEscalation(Incident incident, User user) {
        IncidentHistory history = new IncidentHistory();
        history.setAction(HistoryAction.ESCALATED);
        history.setIncident(incident);
        history.setPerformedBy(user);
        history.setNewValue("Incident escalated to manager");
        historyRepository.save(history);
    }

    public List<IncidentHistory> getHistoryForIncident(Long incidentId) {
        return historyRepository.findByIncidentIdOrderByTimestampDesc(incidentId);
    }

    public List<IncidentHistory> getHistoryByUser(Long userId) {
        return historyRepository.findByPerformedById(userId);
    }
}