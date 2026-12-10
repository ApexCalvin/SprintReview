package com.example.journal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiHomeController {

    @GetMapping("/")
    public String home() {
        return "Sprint Review API is running. Explore the API at /swagger-ui/index.html.";
    }
}
