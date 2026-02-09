package com.marco.incident.incident_management.repository;

import com.marco.incident.incident_management.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}

