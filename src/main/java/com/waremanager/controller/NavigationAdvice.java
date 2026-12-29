package com.waremanager.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavigationAdvice {
    @ModelAttribute("navSection")
    public String navSection(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String section = path.isEmpty() ? "" : path.substring(1).split("/", 2)[0];
        return section.equals("substitutes") ? "orders" : section;
    }
}
