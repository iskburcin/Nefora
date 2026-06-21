package com.nefora.admin.controller;

import com.nefora.admin.client.BackendApiClient;
import com.nefora.admin.dto.CategoryDto;
import com.nefora.admin.dto.ExerciseDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/exercises")
public class ExerciseManagementController {

    private final BackendApiClient backendApiClient;

    public ExerciseManagementController(BackendApiClient backendApiClient) {
        this.backendApiClient = backendApiClient;
    }

    @GetMapping
    public String listExercises(HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        List<ExerciseDto> exercises = backendApiClient.getExercises(token);
        model.addAttribute("exercises", exercises);
        return "exercises/list";
    }

    @GetMapping("/new")
    public String showCreateForm(HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        List<CategoryDto> categories = backendApiClient.getCategories(token);
        model.addAttribute("categories", categories);
        model.addAttribute("exercise", new ExerciseDto());
        return "exercises/form";
    }

    @PostMapping("/new")
    public String createExercise(@ModelAttribute("exercise") ExerciseDto exercise, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.createExercise(token, exercise);
        return "redirect:/exercises";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        List<CategoryDto> categories = backendApiClient.getCategories(token);
        ExerciseDto exercise = backendApiClient.getExercises(token).stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Exercise not found"));
        model.addAttribute("categories", categories);
        model.addAttribute("exercise", exercise);
        return "exercises/form";
    }

    @PostMapping("/{id}/edit")
    public String updateExercise(@PathVariable("id") Long id, @ModelAttribute("exercise") ExerciseDto exercise, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.updateExercise(token, id, exercise);
        return "redirect:/exercises";
    }

    @PostMapping("/{id}/delete")
    public String deleteExercise(@PathVariable("id") Long id, HttpSession session) {
        String token = (String) session.getAttribute("jwt");
        backendApiClient.deleteExercise(token, id);
        return "redirect:/exercises";
    }
}
