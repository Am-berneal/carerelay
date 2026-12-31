package com.carerelay.web;

import com.carerelay.model.AppUser;
import com.carerelay.model.Handoff;
import com.carerelay.model.HandoffStatus;
import com.carerelay.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/handoff")
public class HandoffController {

    private final HandoffService handoffs;
    private final HandoffPdfService pdf;
    private final UserService users;
    private final AiSummaryService ai;
    private final WardClock clock;
    private final CurrentUser current;

    public HandoffController(HandoffService handoffs, HandoffPdfService pdf, UserService users, AiSummaryService ai,
                             WardClock clock, CurrentUser current) {
        this.handoffs = handoffs;
        this.pdf = pdf;
        this.users = users;
        this.ai = ai;
        this.clock = clock;
        this.current = current;
    }

    /** Outgoing nurse: all my patients, one SBAR open at a time. */
    @GetMapping
    public String outgoing(@RequestParam(required = false) Long p, Model model) {
        AppUser me = current.get();
        List<Handoff> list = handoffs.prepare(me);
        Handoff selected = list.stream().filter(h -> p != null && h.getId().equals(p)).findFirst()
                .orElse(list.stream().filter(Handoff::isEditable).findFirst().orElse(list.isEmpty() ? null : list.get(0)));
        model.addAttribute("list", list);
        model.addAttribute("selected", selected);
        model.addAttribute("ready", list.stream().filter(h -> !h.isEditable()).count());
        model.addAttribute("queried", list.stream().filter(h -> h.getStatus() == HandoffStatus.QUERIED).toList());
        model.addAttribute("nextNurses", users.nurses().stream().filter(n -> !n.getId().equals(me.getId())).toList());
        model.addAttribute("canStart", handoffs.canStart());
        model.addAttribute("shiftEnd", clock.shiftEnd());
        model.addAttribute("aiEnabled", ai.isEnabled());
        return "handoff";
    }

    @PostMapping("/{id}/save")
    public String save(@PathVariable Long id, @RequestParam String situation, @RequestParam String background,
                       @RequestParam String assessment, @RequestParam String recommendation,
                       @RequestParam(required = false) String pendingTasks, @RequestParam(required = false) String action,
                       @RequestParam(required = false) Long toNurse, RedirectAttributes flash) {
        AppUser me = current.get();
        try {
            handoffs.save(id, me, situation, background, assessment, recommendation, pendingTasks);
            if ("summary".equals(action)) {
                var s = handoffs.summarise(id, me);
                flash.addFlashAttribute("ok", "Summary added" + ("Gemini".equals(s.source()) ? " by Gemini." : "."));
            } else if ("rebuild".equals(action)) {
                handoffs.rebuild(id, me);
                flash.addFlashAttribute("ok", "SBAR filled in again from the latest records.");
            } else if ("submit".equals(action)) {
                handoffs.submit(id, me, toNurse);
                Handoff h = handoffs.get(id);
                flash.addFlashAttribute("ok", h.getPatient().getName() + " handed over to " + h.getToNurse().getFullName() + ".");
                flash.addFlashAttribute("relay", true);
                return "redirect:/handoff";
            } else {
                flash.addFlashAttribute("ok", "Draft saved.");
            }
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/handoff?p=" + id;
    }

    @PostMapping("/{id}/answer")
    public String answer(@PathVariable Long id, @RequestParam String answer, RedirectAttributes flash) {
        try {
            handoffs.answer(id, current.get(), answer);
            flash.addFlashAttribute("ok", "Answer sent.");
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/handoff?p=" + id;
    }

    /** Incoming nurse: read and acknowledge each patient. */
    @GetMapping("/incoming")
    public String incoming(Model model) {
        List<Handoff> list = handoffs.incoming(current.get());
        model.addAttribute("list", list);
        model.addAttribute("seals", handoffs.seals(list));
        model.addAttribute("acked", list.stream().filter(h -> h.getStatus() == HandoffStatus.ACKNOWLEDGED).count());
        model.addAttribute("fromNurse", list.isEmpty() ? null : list.get(0).getFromNurse());
        model.addAttribute("submittedAt", list.stream().map(Handoff::getSubmittedAt).filter(t -> t != null).max(java.util.Comparator.naturalOrder()).orElse(null));
        return "incoming";
    }

    @PostMapping("/{id}/ack")
    public String ack(@PathVariable Long id, RedirectAttributes flash) {
        try {
            handoffs.acknowledge(id, current.get());
            Handoff h = handoffs.get(id);
            flash.addFlashAttribute("ok", "You are now looking after " + h.getPatient().getName() + " (Bed " + h.getPatient().getBedNo() + ").");
            flash.addFlashAttribute("ackId", id);
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/handoff/incoming";
    }

    @PostMapping("/{id}/ask")
    public String ask(@PathVariable Long id, @RequestParam String question, RedirectAttributes flash) {
        try {
            handoffs.ask(id, current.get(), question);
            flash.addFlashAttribute("ok", "Question sent to " + handoffs.get(id).getFromNurse().getFullName() + ".");
        } catch (CareException e) {
            flash.addFlashAttribute("warn", e.getMessage());
        }
        return "redirect:/handoff/incoming";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        Handoff h = handoffs.get(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=handoff-bed-" + h.getPatient().getBedNo() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.pdf(h));
    }
}
