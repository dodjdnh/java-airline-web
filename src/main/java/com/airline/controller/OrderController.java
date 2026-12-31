package com.airline.controller;

import com.airline.entity.Flight;
import com.airline.entity.TicketOrder;
import com.airline.entity.User;
import com.airline.service.FlightService;
import com.airline.service.OrderService;
import com.airline.service.PassengerService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final FlightService flightService;
    private final PassengerService passengerService;

    @GetMapping
    public String myOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("orders", orderService.listByUser(user.getId()));
        return "orders";
    }

    @GetMapping("/book/{flightId}")
    public String bookPage(@PathVariable Long flightId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        Flight flight = flightService.findById(flightId);
        model.addAttribute("flight", flight);
        model.addAttribute("passengers", passengerService.listByUser(user.getId()));
        return "book";
    }

    @PostMapping("/book")
    public String book(@RequestParam Long flightId,
                       @RequestParam Long passengerId,
                       @RequestParam String cabinType,
                       HttpSession session,
                       RedirectAttributes ra) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            orderService.bookTicket(user.getId(), passengerId, flightId, cabinType);
            ra.addFlashAttribute("msg", "下单锁座成功，请完成模拟支付");
            return "redirect:/orders";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders/book/" + flightId;
        }
    }

    @PostMapping("/pay/{id}")
    public String pay(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            orderService.payOrder(id, user.getId());
            ra.addFlashAttribute("msg", "模拟支付成功，已出票");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/refund/{id}")
    public String refund(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            orderService.refundOrder(id, user.getId());
            ra.addFlashAttribute("msg", "退票成功，对应舱位余票已恢复");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    @GetMapping("/reschedule/{id}")
    public String reschedulePage(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        TicketOrder order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("flights", flightService.findAll());
        return "reschedule";
    }

    @PostMapping("/reschedule/{id}")
    public String reschedule(@PathVariable Long id,
                             @RequestParam Long newFlightId,
                             @RequestParam String newCabinType,
                             HttpSession session,
                             RedirectAttributes ra) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            orderService.rescheduleOrder(id, user.getId(), newFlightId, newCabinType);
            ra.addFlashAttribute("msg", "改签成功，原航班余票已返还");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }
}
