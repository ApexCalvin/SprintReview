package com.example.journal.hashtag;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = {
        // Production-style frontend: Compose publishes the Nginx container on port 5500.
        "http://localhost:5500",
        // Same frontend through IPv4 loopback; browsers treat this as a distinct origin.
        "http://127.0.0.1:5500",
        // Vite development server used for frontend hot reload on port 5173.
        "http://localhost:5173",
        // Same Vite server through IPv4 loopback; browsers treat this as a distinct origin.
        "http://127.0.0.1:5173"
})
@RequestMapping("/api/hashtags")
public class HashtagController {
    private final HashtagService service;

    public HashtagController(HashtagService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HashtagResponse create(@Valid @RequestBody HashtagRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<HashtagResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public HashtagResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public HashtagResponse update(@PathVariable Long id, @Valid @RequestBody HashtagRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
