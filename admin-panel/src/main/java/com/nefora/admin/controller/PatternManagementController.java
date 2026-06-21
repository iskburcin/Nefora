package com.nefora.admin.controller;

import com.nefora.admin.client.BackendApiClient;
import com.nefora.admin.dto.PatternDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/patterns")
public class PatternManagementController {

    private final BackendApiClient backendApiClient;

    public PatternManagementController(BackendApiClient backendApiClient) {
        this.backendApiClient = backendApiClient;
    }

    @GetMapping
    public String listPatterns(HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        List<PatternDto> patterns = backendApiClient.getBreathPatterns(token);
        model.addAttribute("patterns", patterns);
        return "patterns/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("pattern", new PatternDto());
        return "patterns/form";
    }

    @PostMapping("/new")
    public String createPattern(@ModelAttribute("pattern") PatternDto pattern, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.createBreathPattern(token, pattern);
        return "redirect:/patterns";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        PatternDto pattern = backendApiClient.getBreathPatterns(token).stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pattern not found"));
        model.addAttribute("pattern", pattern);
        return "patterns/form";
    }

    @PostMapping("/{id}/edit")
    public String updatePattern(@PathVariable("id") Long id, @ModelAttribute("pattern") PatternDto pattern, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.updateBreathPattern(token, id, pattern);
        return "redirect:/patterns";
    }

    @PostMapping("/{id}/delete")
    public String deletePattern(@PathVariable("id") Long id, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.deleteBreathPattern(token, id);
        return "redirect:/patterns";
    }
}
