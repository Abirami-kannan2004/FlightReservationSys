
package com.deloitte.spring.mvc.frs.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import com.deloitte.spring.mvc.frs.model.SearchForm;
import com.deloitte.spring.mvc.frs.service.FlightService;
import com.deloitte.spring.mvc.frs.validator.SearchFormValidator;

/** Handles flight search and listing. */
@Controller
@RequestMapping("/flights")
public class FlightController {

    private final FlightService flightService;
    private final SearchFormValidator searchFormValidator;

    public FlightController(FlightService flightService, SearchFormValidator searchFormValidator) {
        this.flightService = flightService;
        this.searchFormValidator = searchFormValidator;
    }

    /** Validates the search form with Spring. On errors it shows the home page with messages next to the fields. */
    @GetMapping("/search")
    public String search(@ModelAttribute("searchForm") SearchForm form,
                         BindingResult result, Model model) {

        searchFormValidator.validate(form, result);
        if (result.hasErrors()) {
            model.addAttribute("today", LocalDate.now());   // home.jsp uses it as the minimum date
            return "home";                                  // the typed values are kept
        }

        String source = form.getSource().trim();
        String destination = form.getDestination().trim();

        model.addAttribute("flights", flightService.search(source, destination, form.getDate()));
        model.addAttribute("source", source);
        model.addAttribute("destination", destination);
        model.addAttribute("date", form.getDate());
        return "flights";                                   // flights.jsp needs no change
    }
}
