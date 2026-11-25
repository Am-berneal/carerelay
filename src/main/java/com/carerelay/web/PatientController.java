package com.carerelay.web;

import com.carerelay.core.ChartMath;
import com.carerelay.core.News2Calculator;
import com.carerelay.dto.VitalsForm;
import com.carerelay.model.*;
import com.carerelay.repository.HandoffRepository;
import com.carerelay.service.DoseService;
import com.carerelay.service.PatientService;
import com.carerelay.service.VitalService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/patients")
public class PatientController {

    /** One dot on the NEWS2 trend chart. */
    public record ChartPoint(double x, double y, int score, String label) { }

    static final double CHART_W = 640, CHART_H = 170, CHART_PAD = 24;
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    private final PatientService patients;
    private final VitalService vitals;
    private final DoseService doses;
    private final HandoffRepository handoffs;
    private final CurrentUser current;

    public PatientController(PatientService patients, VitalService vitals, DoseService doses,
                             HandoffRepository handoffs, CurrentUser current) {
        this.patients = patients;
        this.vitals = vitals;
        this.doses = doses;
        this.handoffs = handoffs;
        this.current = current;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        AppUser me = current.get();
        var beds = patients.board(me).stream().filter(b -> !b.isEmpty())
                .filter(b -> q == null || q.isBlank()
                        || b.patient().getName().toLowerCase().contains(q.toLowerCase())
                        || b.patient().getUhid().contains(q.trim())
                        || String.valueOf(b.bedNo()).equals(q.trim()))
                .toList();
        model.addAttribute("beds", beds);
        model.addAttribute("q", q);
        return "patients";
    }

    @GetMapping("/{id}")
    public String chart(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("form")) model.addAttribute("form", new VitalsForm());
        fillChart(patients.get(id), model);
        return "chart";
    }

    @PostMapping("/{id}/vitals")
    public String addVitals(@PathVariable Long id, @Valid @ModelAttribute("form") VitalsForm form, BindingResult result,
                            Model model, RedirectAttributes flash) {
        Patient p = patients.get(id);
        if (!result.hasErrors()) {
            Map<String, String> problems = vitals.check(form);
            problems.forEach((field, msg) -> result.rejectValue(field, "range", msg));
        }
        if (result.hasErrors()) {
            model.addAttribute("formOpen", true);
            model.addAttribute("errorCount", result.getErrorCount());
            fillChart(p, model);
            return "chart";
        }
        VitalSign v = vitals.record(p, form, current.get());
        flash.addFlashAttribute("ok", "Vitals saved for " + p.getName() + ". NEWS2 score " + v.getNews2Score()
                + (v.getRisk() == com.carerelay.core.News2Calculator.Risk.HIGH ? " - doctor and head nurse alerted." :
                   v.getRisk() == com.carerelay.core.News2Calculator.Risk.MEDIUM ? " - urgent review requested." : "."));
        flash.addFlashAttribute("newScore", v.getNews2Score());
        return "redirect:/patients/" + id;
    }

    private void fillChart(Patient p, Model model) {
        List<VitalSign> history = patients.history(p);           // newest first
        List<VitalSign> oldestFirst = new ArrayList<>(history.subList(0, Math.min(8, history.size())));
        Collections.reverse(oldestFirst);
        List<Integer> scores = oldestFirst.stream().map(VitalSign::getNews2Score).toList();
        double max = Math.max(8, scores.stream().mapToInt(Integer::intValue).max().orElse(0) + 2);

        model.addAttribute("patient", p);
        model.addAttribute("history", history);
        model.addAttribute("latest", history.isEmpty() ? null : history.get(0));
        model.addAttribute("chartPoints", ChartMath.polyline(scores, CHART_W, CHART_H, CHART_PAD, max));
        List<ChartPoint> pts = new ArrayList<>();
        String[] xy = ChartMath.polyline(scores, CHART_W, CHART_H, CHART_PAD, max).split(" ");
        for (int i = 0; i < oldestFirst.size() && !xy[0].isEmpty(); i++) {
            String[] c = xy[i].split(",");
            pts.add(new ChartPoint(Double.parseDouble(c[0]), Double.parseDouble(c[1]), scores.get(i),
                    oldestFirst.get(i).getRecordedAt().format(HM)));
        }
        model.addAttribute("chartPts", pts);
        model.addAttribute("chartScores", scores);
        model.addAttribute("chartMax", max);
        model.addAttribute("chartW", CHART_W);
        model.addAttribute("chartH", CHART_H);
        model.addAttribute("chartPad", CHART_PAD);
        int score = history.isEmpty() ? 0 : history.get(0).getNews2Score();
        model.addAttribute("gaugeDash", ChartMath.arc(Math.min(score, 20), 20, 52));
        News2Calculator.Risk risk = history.isEmpty() ? null : history.get(0).getRisk();
        model.addAttribute("gaugeColor", risk == null ? "#94A3B8" : risk == News2Calculator.Risk.HIGH ? "#DC2626"
                : risk == News2Calculator.Risk.LOW ? "#16A34A" : "#D97706");
        model.addAttribute("gaugeFull", ChartMath.arc(20, 20, 52));
        model.addAttribute("doses", doses.forPatientToday(p));
        model.addAttribute("handoffs", handoffs.findByPatientAndStatusOrderBySubmittedAtDesc(p, HandoffStatus.ACKNOWLEDGED));
    }
}
