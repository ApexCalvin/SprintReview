package com.example.journal.hashtag;

import com.example.journal.entry.JournalEntry;
import com.example.journal.entry.JournalEntryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class HashtagService {
    private final HashtagRepository hashtagRepository;
    private final JournalEntryRepository journalEntryRepository;

    public HashtagService(HashtagRepository hashtagRepository, JournalEntryRepository journalEntryRepository) {
        this.hashtagRepository = hashtagRepository;
        this.journalEntryRepository = journalEntryRepository;
    }

    public HashtagResponse create(HashtagRequest request) {
        String name = normalizeName(request.name());
        if (hashtagRepository.findByNameIgnoreCase(name).isPresent()) {
            throw duplicateName(name);
        }
        return toResponse(hashtagRepository.save(new Hashtag(name)));
    }

    @Transactional(readOnly = true)
    public List<HashtagResponse> findAll() {
        return hashtagRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HashtagResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    public HashtagResponse update(Long id, HashtagRequest request) {
        Hashtag hashtag = getEntity(id);
        String name = normalizeName(request.name());
        hashtagRepository.findByNameIgnoreCase(name)
                .filter(existing -> !id.equals(existing.getId()))
                .ifPresent(existing -> { throw duplicateName(name); });
        hashtag.rename(name);
        return toResponse(hashtagRepository.save(hashtag));
    }

    public void delete(Long id) {
        Hashtag hashtag = getEntity(id);
        List<JournalEntry> entries = journalEntryRepository.findAllByHashtags_Id(id);
        entries.forEach(entry -> {
            entry.removeHashtag(hashtag);
            journalEntryRepository.save(entry);
        });
        hashtagRepository.delete(hashtag);
    }

    /** Reuses a previously saved hashtag or creates it when an entry introduces a new one. */
    public Hashtag getOrCreate(String input) {
        String name = normalizeName(input);
        return hashtagRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> hashtagRepository.save(new Hashtag(name)));
    }

    private Hashtag getEntity(Long id) {
        return hashtagRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Hashtag " + id + " was not found"));
    }

    private String normalizeName(String input) {
        String name = input.trim().replaceFirst("^#+", "").trim();
        if (name.isBlank() || name.chars().anyMatch(Character::isWhitespace) || name.contains("#")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Hashtags must be non-empty and cannot contain spaces or # after the prefix");
        }
        String lowerCaseName = name.toLowerCase(Locale.ROOT);
        String capitalizedName = lowerCaseName.substring(0, 1).toUpperCase(Locale.ROOT) + lowerCaseName.substring(1);
        if (capitalizedName.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hashtags must be 50 characters or fewer");
        }
        return capitalizedName;
    }

    private HashtagResponse toResponse(Hashtag hashtag) {
        return new HashtagResponse(hashtag.getId(), hashtag.getName());
    }

    private ResponseStatusException duplicateName(String name) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Hashtag " + name + " already exists");
    }
}
