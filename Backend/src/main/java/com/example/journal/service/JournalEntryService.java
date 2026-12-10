package com.example.journal.service;

import com.example.journal.entity.JournalEntry;
import com.example.journal.model.JournalEntryRequest;
import com.example.journal.repository.JournalEntryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class JournalEntryService {
    private final JournalEntryRepository repository;

    public JournalEntryService(JournalEntryRepository repository) {
        this.repository = repository;
    }

    public JournalEntry create(JournalEntryRequest request) {
        return repository.save(new JournalEntry(request.title().trim(), request.content().trim()));
    }

    @Transactional(readOnly = true)
    public List<JournalEntry> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public JournalEntry findById(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    public JournalEntry update(Long id, JournalEntryRequest request) {
        JournalEntry entry = repository.findById(id).orElseThrow(() -> notFound(id));
        entry.update(request.title().trim(), request.content().trim());
        return repository.save(entry);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Journal entry " + id + " was not found");
    }
}
