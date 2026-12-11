package com.example.journal.entry;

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
@RequestMapping("/api/entries")
public class JournalEntryController {
    private final JournalEntryService service;

    public JournalEntryController(JournalEntryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JournalEntryResponse create(@Valid @RequestBody JournalEntryRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<JournalEntryResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public JournalEntryResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public JournalEntryResponse update(@PathVariable Long id, @Valid @RequestBody JournalEntryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
