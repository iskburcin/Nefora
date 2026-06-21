package com.nefora.admin.controller;

import com.nefora.admin.client.BackendApiClient;
import com.nefora.admin.dto.CategoryDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/categories")
public class CategoryManagementController {

    private final BackendApiClient backendApiClient;

    public CategoryManagementController(BackendApiClient backendApiClient) {
        this.backendApiClient = backendApiClient;
    }

    @GetMapping
    public String listCategories(HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        List<CategoryDto> categories = backendApiClient.getCategories(token);
        model.addAttribute("categories", categories);
        return "categories/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new CategoryDto());
        return "categories/form";
    }

    @PostMapping("/new")
    public String createCategory(@ModelAttribute("category") CategoryDto category, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.createCategory(token, category);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        CategoryDto category = backendApiClient.getCategories(token).stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        model.addAttribute("category", category);
        return "categories/form";
    }

    @PostMapping("/{id}/edit")
    public String updateCategory(@PathVariable("id") Long id, @ModelAttribute("category") CategoryDto category, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.updateCategory(token, id, category);
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable("id") Long id, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.deleteCategory(token, id);
        return "redirect:/categories";
    }
}
