package com.marco.incident.incident_management.controller;

import com.marco.incident.incident_management.model.Client;
import com.marco.incident.incident_management.model.Role;
import com.marco.incident.incident_management.model.User;
import com.marco.incident.incident_management.service.ClientService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // List all clients
    @GetMapping
    public String listClients(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("currentUser", currentUser);
        return "client-list";
    }

    // Show create client form
    @GetMapping("/new")
    public String showCreateForm(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("client", new Client());
        model.addAttribute("currentUser", currentUser);
        return "client-form";
    }

    // Create new client
    @PostMapping("/create")
    public String createClient(@Valid @ModelAttribute Client client,
                              BindingResult result,
                              HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            return "client-form";
        }

        clientService.createClient(client);
        return "redirect:/clients?message=Client created successfully";
    }

    // Show edit client form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        Client client = clientService.getClientById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        model.addAttribute("client", client);
        model.addAttribute("currentUser", currentUser);
        return "client-form";
    }

    // Update client
    @PostMapping("/{id}/update")
    public String updateClient(@PathVariable Long id,
                              @Valid @ModelAttribute Client client,
                              BindingResult result,
                              HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            return "client-form";
        }

        clientService.updateClient(id, client);
        return "redirect:/clients?message=Client updated successfully";
    }

    // Delete client (managers only)
    @PostMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Only managers can delete
        if (currentUser.getRole() != Role.MANAGER) {
            return "redirect:/clients?error=unauthorized";
        }

        clientService.deleteClient(id);
        return "redirect:/clients?message=Client deleted successfully";
    }
}