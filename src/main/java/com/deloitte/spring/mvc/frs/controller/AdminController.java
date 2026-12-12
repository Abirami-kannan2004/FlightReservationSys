
// filename: AdminController.java
package com.deloitte.spring.mvc.frs.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.deloitte.spring.mvc.frs.exception.DuplicateFlightException;
import com.deloitte.spring.mvc.frs.model.FlightForm;
import com.deloitte.spring.mvc.frs.service.AdminService;
import com.deloitte.spring.mvc.frs.validator.FlightFormValidator;

/** Admin pages. The AuthInterceptor already blocks everyone except admins from /admin/**. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final FlightFormValidator flightFormValidator;

    public AdminController(AdminService adminService, FlightFormValidator flightFormValidator) {
        this.adminService = adminService;
        this.flightFormValidator = flightFormValidator;
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin-dashboard";
    }

    @GetMapping("/flights/add")
    public String showAddFlight(Model model) {
        model.addAttribute("flightForm", new FlightForm());
        return "add-flight";
    }

    @PostMapping("/flights/add")
    public String addFlight(@ModelAttribute("flightForm") FlightForm form,
                            BindingResult result, RedirectAttributes redirect) {
        flightFormValidator.validate(form, result);

        if (!result.hasFieldErrors("flightNumber") && adminService.isFlightNumberTaken(form.getFlightNumber())) {
            result.rejectValue("flightNumber", "duplicate", "This flight number already exists.");
        }
        if (result.hasErrors()) {
            return "add-flight";           // stay on the form; the entered values are kept
        }
        try {
            adminService.addFlight(form);
        } catch (DuplicateFlightException e) {
            result.rejectValue("flightNumber", "duplicate", e.getMessage());
            return "add-flight";
        }
        redirect.addFlashAttribute("success",
                "Flight " + form.getFlightNumber().trim().toUpperCase() + " added successfully.");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/flights")
    public String viewFlights(Model model) {
        model.addAttribute("upcoming", adminService.getUpcomingJourneys());
        model.addAttribute("completed", adminService.getCompletedJourneys());
        return "view-flights";
    }
}
