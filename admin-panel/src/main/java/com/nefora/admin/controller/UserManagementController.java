package com.nefora.admin.controller;

import com.nefora.admin.client.BackendApiClient;
import com.nefora.admin.dto.PageDto;
import com.nefora.admin.dto.UserDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserManagementController {

    private final BackendApiClient backendApiClient;

    public UserManagementController(BackendApiClient backendApiClient) {
        this.backendApiClient = backendApiClient;
    }

    @GetMapping
    public String listUsers(@RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            HttpSession session,
                            Model model) {
        String token = (String) session.getAttribute("jwt");
        PageDto<UserDto> usersPage = backendApiClient.getUsers(token, page, size);
        model.addAttribute("usersPage", usersPage);
        return "users/list";
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable("id") Long id, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.toggleUserStatus(token, id);
        return "redirect:/users";
    }
}
