package com.carerelay.web;

import com.carerelay.service.AlertService;
import com.carerelay.service.CareException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alerts")
public class AlertController {

    private final AlertService alerts;
    private final CurrentUser current;

    public AlertController(AlertService alerts, CurrentUser current) {
        this.alerts = alerts;
        this.current = current;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "open") String tab, Model model) {
        model.addAttribute("tab", tab);
        model.addAttribute("alerts", switch (tab) {
            case "resolved" -> alerts.resolved();
            case "all" -> alerts.all();
            default -> alerts.open();
        });
        model.addAttribute("resolvedCount", alerts.resolved().size());
        return "alerts";
    }

    @PostMapping("/{id}/resolve")
    public String resolve(@PathVariable Long id, @RequestParam(required = false) String resolution, RedirectAttributes flash) {
        try {
            alerts.resolve(id, current.get(), resolution);
            flash.addFlashAttribute("ok", "Alert marked as resolved.");
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/alerts";
    }
}
