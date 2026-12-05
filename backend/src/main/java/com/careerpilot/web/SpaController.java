package com.careerpilot.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class SpaController {

    @GetMapping({"/", "/login", "/login/register", "/home", "/profile", "/assessment",
            "/assessment/result", "/chat", "/plans", "/plans/{id}", "/directions",
            "/teacher/students", "/admin/library", "/admin/ops"})
    String index() {
        return "forward:/index.html";
    }
}
