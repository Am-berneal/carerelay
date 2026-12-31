package com.carerelay.web;

import com.carerelay.core.DoseWindow;
import com.carerelay.model.AppUser;
import com.carerelay.model.HandoffStatus;
import com.carerelay.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/** Data every page needs (who is logged in, shift, badge counts) and friendly error pages. */
@ControllerAdvice
public class GlobalAdvice {

    private final CurrentUser current;
    private final WardClock clock;
    private final AlertService alerts;
    private final DoseService doses;
    private final HandoffService handoffs;

    public GlobalAdvice(CurrentUser current, WardClock clock, AlertService alerts, DoseService doses, HandoffService handoffs) {
        this.current = current;
        this.clock = clock;
        this.alerts = alerts;
        this.doses = doses;
        this.handoffs = handoffs;
    }

    @ModelAttribute
    public void common(Model model, HttpServletRequest request) {
        model.addAttribute("path", request.getRequestURI());
        if (request.getRequestURI().startsWith("/login")) return;
        AppUser me = current.get();
        model.addAttribute("me", me);
        model.addAttribute("wardName", PatientService.WARD_NAME);
        model.addAttribute("shift", clock.shift());
        model.addAttribute("shiftProgress", clock.shiftProgress());
        model.addAttribute("minutesLeft", clock.minutesLeft());
        model.addAttribute("now", clock.now());
        if (me != null) {
            model.addAttribute("openAlerts", alerts.openCount());
            var round = doses.round();
            model.addAttribute("dueCount", round.get(DoseWindow.Status.OVERDUE).size() + round.get(DoseWindow.Status.DUE).size());
            long waiting = handoffs.incoming(me).stream()
                    .filter(h -> h.getStatus() == HandoffStatus.SUBMITTED || h.getStatus() == HandoffStatus.QUERIED).count();
            model.addAttribute("incomingCount", waiting);
        }
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound(NotFoundException e) {
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("status", 404);
        mv.addObject("message", e.getMessage());
        return mv;
    }
}
