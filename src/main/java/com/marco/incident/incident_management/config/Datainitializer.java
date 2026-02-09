package com.marco.incident.incident_management.config;

import com.marco.incident.incident_management.model.*;
import com.marco.incident.incident_management.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Datainitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   ClientRepository clientRepository,
                                   IncidentRepository incidentRepository) {
        return args -> {
            // Only initialize if database is empty
            if (userRepository.count() == 0) {
                System.out.println("Initializing database with sample data...");
                
                // Create users
                User operator = new User();
                operator.setUsername("operator");
                operator.setPassword("operator123"); // In production, hash this!
                operator.setFullName("John Doe");
                operator.setEmail("operator@example.com");
                operator.setRole(Role.OPERATOR);
                userRepository.save(operator);
                
                User manager = new User();
                manager.setUsername("manager");
                manager.setPassword("manager123"); // In production, hash this!
                manager.setFullName("Jane Smith");
                manager.setEmail("manager@example.com");
                manager.setRole(Role.MANAGER);
                userRepository.save(manager);
                
                System.out.println("Created demo users:");
                System.out.println("  - operator / operator123 (OPERATOR)");
                System.out.println("  - manager / manager123 (MANAGER)");
                
                // Create clients
                Client client1 = new Client();
                client1.setName("Acme Corporation");
                client1.setEmail("contact@acme.com");
                client1.setPhone("+351 123 456 789");
                client1.setContactPerson("Alice Johnson");
                clientRepository.save(client1);
                
                Client client2 = new Client();
                client2.setName("TechStart Inc.");
                client2.setEmail("info@techstart.com");
                client2.setPhone("+351 987 654 321");
                client2.setContactPerson("Bob Williams");
                clientRepository.save(client2);
                
                Client client3 = new Client();
                client3.setName("Global Solutions Ltd.");
                client3.setEmail("support@globalsolutions.com");
                client3.setPhone("+351 555 123 456");
                client3.setContactPerson("Carol Davis");
                clientRepository.save(client3);
                
                System.out.println("Created 3 demo clients");
                
                // Create sample incidents
                Incident incident1 = new Incident();
                incident1.setTitle("Server outage in production environment");
                incident1.setDescription("Production server cluster experienced complete outage. All customer-facing services are currently down. Initial investigation suggests database connection pool exhaustion.");
                incident1.setImpact(Impact.HIGH);
                incident1.setUrgency(Urgency.HIGH);
                incident1.setPriority(Priority.CRITICAL);
                incident1.setStatus(Status.OPEN);
                incident1.setClient(client1);
                incident1.setReporter(operator);
                incident1.setSlaHours(4);
                incident1.setSlaDeadline(java.time.LocalDateTime.now().plusHours(4));
                incidentRepository.save(incident1);
                
                Incident incident2 = new Incident();
                incident2.setTitle("Email service performance degradation");
                incident2.setDescription("Users reporting slow email delivery and timeout errors when sending messages. System is operational but degraded.");
                incident2.setImpact(Impact.MEDIUM);
                incident2.setUrgency(Urgency.MEDIUM);
                incident2.setPriority(Priority.MEDIUM);
                incident2.setStatus(Status.IN_PROGRESS);
                incident2.setClient(client2);
                incident2.setReporter(manager);
                incident2.setAssignedTo(operator);
                incident2.setSlaHours(24);
                incident2.setSlaDeadline(java.time.LocalDateTime.now().plusHours(24));
                incidentRepository.save(incident2);
                
                Incident incident3 = new Incident();
                incident3.setTitle("Backup job failure - daily routine");
                incident3.setDescription("Automated daily backup job failed to complete successfully. Data integrity may be at risk. Requires immediate investigation.");
                incident3.setImpact(Impact.HIGH);
                incident3.setUrgency(Urgency.MEDIUM);
                incident3.setPriority(Priority.HIGH);
                incident3.setStatus(Status.OPEN);
                incident3.setClient(client3);
                incident3.setReporter(operator);
                incident3.setSlaHours(8);
                incident3.setSlaDeadline(java.time.LocalDateTime.now().plusHours(8));
                incidentRepository.save(incident3);
                
                System.out.println("Created 3 demo incidents");
                System.out.println("Database initialization completed!");
            }
        };
    }
}