package com.mentalcream.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class PageController {

    @GetMapping("/swagger")
    public String swagger() {
        return "redirect:/swagger-ui.html";
    }

    @GetMapping({"/stats", "/stats-view"})
    public String stats(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart, Model model) {
        LocalDate start = (weekStart != null) ? weekStart : LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        model.addAttribute("weekStart", start);
        return "stats";
    }
}
