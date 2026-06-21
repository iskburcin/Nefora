package com.nefora.admin.controller;

import com.nefora.admin.client.BackendApiClient;
import com.nefora.admin.dto.AnalyticsSummaryDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final BackendApiClient backendApiClient;

    public DashboardController(BackendApiClient backendApiClient) {
        this.backendApiClient = backendApiClient;
    }

    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        String token = (String) session.getAttribute("jwt");
        AnalyticsSummaryDto summary = backendApiClient.getAnalyticsSummary(token);
        model.addAttribute("summary", summary);
        return "dashboard";
    }
}
