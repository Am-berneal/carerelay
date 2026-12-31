package com.carerelay.web;

import com.carerelay.dto.ShiftBar;
import com.carerelay.service.DashboardService;
import com.carerelay.service.DoseService;
import com.carerelay.service.HandoffService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dash;
    private final DoseService doses;
    private final HandoffService handoffs;

    public DashboardController(DashboardService dash, DoseService doses, HandoffService handoffs) {
        this.dash = dash;
        this.doses = doses;
        this.handoffs = handoffs;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<ShiftBar> bars = doses.missedByShift();
        int max = bars.stream().mapToInt(b -> Math.max(b.morning(), Math.max(b.evening(), b.night()))).max().orElse(1);
        model.addAttribute("onTime", dash.onTimePercent());
        model.addAttribute("missedToday", dash.missedToday());
        model.addAttribute("criticalWeek", dash.criticalAlertsWeek());
        model.addAttribute("onDuty", dash.nursesOnDuty());
        model.addAttribute("bars", bars);
        model.addAttribute("barMax", Math.max(4, max));
        model.addAttribute("split", dash.riskSplit());
        model.addAttribute("donutR", DashboardService.DONUT_R);
        model.addAttribute("donutTotal", dash.riskSplit().stream().mapToInt(r -> r.count()).sum());
        model.addAttribute("recent", handoffs.recent());
        model.addAttribute("handoffService", handoffs);
        return "dashboard";
    }
}
