package com.carerelay.web;

import com.carerelay.service.AuditService;
import com.carerelay.service.LedgerService;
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
    private final LedgerService ledger;

    public AdminController(UserService users, AuditService audit, PatientService patients, LedgerService ledger) {
        this.users = users;
        this.audit = audit;
        this.patients = patients;
        this.ledger = ledger;
    }

    @GetMapping("/admin")
    public String admin(@RequestParam(defaultValue = "staff") String tab, Model model) {
        model.addAttribute("tab", tab);
        model.addAttribute("staff", users.all());
        model.addAttribute("audit", audit.latest());
        model.addAttribute("beds", patients.board(null));
        if ("chain".equals(tab)) {
            model.addAttribute("check", ledger.verify());
            model.addAttribute("blocks", ledger.latest());
            model.addAttribute("chainSize", ledger.size());
            model.addAttribute("head", ledger.head().orElse(null));
        }
        return "admin";
    }
}
