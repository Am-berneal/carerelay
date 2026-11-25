package com.carerelay.web;

import com.carerelay.service.AuditService;
import com.carerelay.service.PatientService;
import com.carerelay.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    private final UserService users;
    private final AuditService audit;
    private final PatientService patients;

    public AdminController(UserService users, AuditService audit, PatientService patients) {
        this.users = users;
        this.audit = audit;
        this.patients = patients;
    }

    @GetMapping("/admin")
    public String admin(@RequestParam(defaultValue = "staff") String tab, Model model) {
        model.addAttribute("tab", tab);
        model.addAttribute("staff", users.all());
        model.addAttribute("audit", audit.latest());
        model.addAttribute("beds", patients.board(null));
        return "admin";
    }
}
