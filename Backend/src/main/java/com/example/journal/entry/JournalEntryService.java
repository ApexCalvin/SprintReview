package com.example.journal.entry;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.journal.hashtag.Hashtag;
import com.example.journal.hashtag.HashtagService;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@Transactional
public class JournalEntryService {
    private final JournalEntryRepository repository;
    private final HashtagService hashtagService;

    public JournalEntryService(JournalEntryRepository repository, HashtagService hashtagService) {
        this.repository = repository;
        this.hashtagService = hashtagService;
    }

    public JournalEntryResponse create(JournalEntryRequest request) {
        JournalEntry entry = new JournalEntry(request.title().trim(), request.content().trim());
        entry.setHashtags(resolveHashtags(request.hashtags()));
        return toResponse(repository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<JournalEntryResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public JournalEntryResponse findById(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> notFound(id)));
    }

    public JournalEntryResponse update(Long id, JournalEntryRequest request) {
        JournalEntry entry = repository.findById(id).orElseThrow(() -> notFound(id));
        entry.update(request.title().trim(), request.content().trim(), resolveHashtags(request.hashtags()));
        return toResponse(repository.save(entry));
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

    private Set<Hashtag> resolveHashtags(Set<String> names) {
        if (names == null) {
            return Set.of();
        }
        return names.stream().map(hashtagService::getOrCreate).collect(Collectors.toSet());
    }

    private JournalEntryResponse toResponse(JournalEntry entry) {
        Set<String> names = entry.getHashtags().stream()
                .map(Hashtag::getName)
                .collect(Collectors.toCollection(TreeSet::new));
        return new JournalEntryResponse(entry.getId(), entry.getTitle(), entry.getContent(),
                entry.getCreatedAt(), entry.getUpdatedAt(), names);
    }
}
