package com.carerelay.web;

import com.carerelay.core.DoseWindow;
import com.carerelay.service.CareException;
import com.carerelay.service.DoseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/medicines")
public class MedicineController {

    private final DoseService doses;
    private final CurrentUser current;

    public MedicineController(DoseService doses, CurrentUser current) {
        this.doses = doses;
        this.current = current;
    }

    @GetMapping
    public String round(Model model) {
        var groups = doses.round();
        model.addAttribute("overdue", groups.get(DoseWindow.Status.OVERDUE));
        model.addAttribute("dueNow", groups.get(DoseWindow.Status.DUE));
        model.addAttribute("nextHour", groups.get(DoseWindow.Status.UPCOMING));
        int[] p = doses.shiftProgress();
        model.addAttribute("given", p[0]);
        model.addAttribute("total", p[1]);
        model.addAttribute("percent", p[1] == 0 ? 0 : p[0] * 100 / p[1]);
        model.addAttribute("reasons", DoseService.SKIP_REASONS);
        return "medicines";
    }

    @PostMapping("/{id}/give")
    public String give(@PathVariable Long id, RedirectAttributes flash) {
        try {
            var d = doses.give(id, current.get());
            flash.addFlashAttribute("ok", d.getDrug() + " " + d.getStrength() + " given to " + d.getPatient().getName() + ".");
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/medicines";
    }

    @PostMapping("/{id}/skip")
    public String skip(@PathVariable Long id, @RequestParam(required = false) String reason,
                       @RequestParam(required = false) String note, RedirectAttributes flash) {
        try {
            var d = doses.skip(id, current.get(), reason, note);
            flash.addFlashAttribute("ok", d.getDrug() + " for Bed " + d.getPatient().getBedNo() + " skipped: " + reason + ".");
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/medicines";
    }
}
