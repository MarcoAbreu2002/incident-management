package com.marco.incident.incident_management.repository;

import com.marco.incident.incident_management.model.Incident;
import com.marco.incident.incident_management.model.Priority;
import com.marco.incident.incident_management.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    
    List<Incident> findByStatus(Status status);
    
    List<Incident> findByPriority(Priority priority);
    
    List<Incident> findByStatusAndPriority(Status status, Priority priority);
    
    List<Incident> findByAssignedToId(Long userId);
    
    List<Incident> findByClientId(Long clientId);
    
    List<Incident> findBySlaBreachedTrue();
    
    @Query("SELECT i FROM Incident i WHERE i.slaDeadline < :deadline AND i.status NOT IN ('RESOLVED', 'CLOSED')")
    List<Incident> findIncidentsAtSlaRisk(LocalDateTime deadline);
    
    @Query("SELECT i FROM Incident i WHERE i.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    List<Incident> findOpenIncidents();
    
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.priority = :priority AND i.status NOT IN ('RESOLVED', 'CLOSED')")
    long countByPriorityAndNotResolved(Priority priority);
    
    @Query("SELECT COUNT(i) FROM Incident i WHERE i.slaBreached = true")
    long countSlaBreached();
    
    @Query("SELECT i FROM Incident i LEFT JOIN i.client c WHERE " +
           "CAST(i.id AS string) LIKE %:searchTerm% OR " +
           "LOWER(i.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Incident> searchIncidents(String searchTerm);
}