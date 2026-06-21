package com.nefora.admin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/plans")
public class TrainingPlanPlaceholderController {

    @GetMapping
    public String placeholder() {
        return "plans/placeholder";
    }
}
