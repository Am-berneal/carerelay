package com.carerelay.web;

import com.carerelay.dto.BedView;
import com.carerelay.model.AppUser;
import com.carerelay.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class BoardController {

    private final PatientService patients;
    private final CurrentUser current;

    public BoardController(PatientService patients, CurrentUser current) {
        this.patients = patients;
        this.current = current;
    }

    @GetMapping("/")
    public String board(Model model) {
        AppUser me = current.get();
        List<BedView> beds = patients.board(me);
        model.addAttribute("beds", beds);
        model.addAttribute("occupied", beds.stream().filter(b -> !b.isEmpty()).count());
        model.addAttribute("critical", beds.stream().filter(b -> "red".equals(b.getLevel())).count());
        model.addAttribute("watch", beds.stream().filter(b -> "amber".equals(b.getLevel())).count());
        model.addAttribute("stable", beds.stream().filter(b -> "green".equals(b.getLevel())).count());
        model.addAttribute("mine", beds.stream().filter(BedView::mine).count());
        model.addAttribute("totalBeds", PatientService.WARD_BEDS);
        return "board";
    }
}
