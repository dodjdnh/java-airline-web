package com.airline.controller;

import com.airline.entity.Flight;
import com.airline.entity.User;
import com.airline.service.FlightService;
import com.airline.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminFlightController {

    private final FlightService flightService;
    private final OrderService orderService;

    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        return user != null && "ADMIN".equals(user.getRole());
    }

    @GetMapping("/flights")
    public String flights(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("flights", flightService.findAll());
        return "admin/flights";
    }

    @PostMapping("/flights/save")
    public String saveFlight(@RequestParam(required = false) Long id,
                             @RequestParam String flightNo,
                             @RequestParam String origin,
                             @RequestParam String destination,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departTime,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arriveTime,
                             @RequestParam BigDecimal ecoPrice,
                             @RequestParam Integer ecoSeats,
                             @RequestParam BigDecimal busPrice,
                             @RequestParam Integer busSeats,
                             @RequestParam(defaultValue = "ON_TIME") String status,
                             HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        Flight flight = new Flight();
        flight.setId(id);
        flight.setFlightNo(flightNo);
        flight.setOrigin(origin);
        flight.setDestination(destination);
        flight.setDepartTime(departTime);
        flight.setArriveTime(arriveTime);
        flight.setEcoPrice(ecoPrice);
        flight.setEcoSeats(ecoSeats);
        flight.setBusPrice(busPrice);
        flight.setBusSeats(busSeats);
        flight.setStatus(status);
        flightService.save(flight);
        return "redirect:/admin/flights";
    }

    @PostMapping("/flights/delete/{id}")
    public String deleteFlight(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        flightService.delete(id);
        return "redirect:/admin/flights";
    }

    @GetMapping("/orders")
    public String allOrders(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("orders", orderService.listAll());
        return "admin/orders";
    }
}
