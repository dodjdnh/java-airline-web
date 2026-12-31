package com.airline.controller;

import com.airline.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @GetMapping("/")
    public String index(@RequestParam(required = false) String origin,
                        @RequestParam(required = false) String destination,
                        @RequestParam(required = false) String departDate,
                        Model model) {
        model.addAttribute("flights", flightService.search(origin, destination, departDate));
        model.addAttribute("origin", origin);
        model.addAttribute("destination", destination);
        model.addAttribute("departDate", departDate);
        return "flights";
    }
}
