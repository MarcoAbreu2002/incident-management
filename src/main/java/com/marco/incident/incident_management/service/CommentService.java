package com.marco.incident.incident_management.service;

import com.marco.incident.incident_management.model.Comment;
import com.marco.incident.incident_management.model.Incident;
import com.marco.incident.incident_management.model.User;
import com.marco.incident.incident_management.repository.CommentRepository;
import com.marco.incident.incident_management.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final IncidentRepository incidentRepository;
    private final IncidentHistoryService historyService;

    public CommentService(CommentRepository commentRepository, 
                         IncidentRepository incidentRepository,
                         IncidentHistoryService historyService) {
        this.commentRepository = commentRepository;
        this.incidentRepository = incidentRepository;
        this.historyService = historyService;
    }

    public Comment addComment(Long incidentId, String text, boolean visibleToClient, User author) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        
        Comment comment = new Comment();
        comment.setText(text);
        comment.setVisibleToClient(visibleToClient);
        comment.setIncident(incident);
        comment.setAuthor(author);
        
        Comment savedComment = commentRepository.save(comment);
        
        // Record in history
        historyService.recordCommentAdded(incident, author, visibleToClient);
        
        return savedComment;
    }

    public List<Comment> getCommentsForIncident(Long incidentId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
        return incident.getComments();
    }

    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}