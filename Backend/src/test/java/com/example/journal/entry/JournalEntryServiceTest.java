package com.example.journal.entry;

import com.example.journal.hashtag.Hashtag;
import com.example.journal.hashtag.HashtagService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JournalEntryServiceTest {
    @Mock private JournalEntryRepository repository;
    @Mock private HashtagService hashtagService;
    @InjectMocks private JournalEntryService service;

    @Test
    void createTrimsAndSavesEntryWithReusableHashtags() {
        when(hashtagService.getOrCreate("travel")).thenReturn(new Hashtag("Travel"));
        when(repository.save(any(JournalEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        JournalEntryResponse created = service.create(new JournalEntryRequest("  Title  ", "  Content  ", Set.of("travel")));

        assertEquals("Title", created.title());
        assertEquals("Content", created.content());
        assertEquals(Set.of("Travel"), created.hashtags());
        verify(hashtagService).getOrCreate("travel");
        verify(repository).save(any(JournalEntry.class));
    }

    @Test
    void findAllReturnsRepositoryEntries() {
        when(repository.findAll()).thenReturn(List.of(new JournalEntry("Title", "Content")));
        assertEquals("Title", service.findAll().getFirst().title());
    }

    @Test
    void findByIdReturnsEntryWhenPresent() {
        when(repository.findById(7L)).thenReturn(Optional.of(new JournalEntry("Title", "Content")));
        assertEquals("Title", service.findById(7L).title());
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.findById(7L));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void updateChangesEntryAndItsHashtags() {
        JournalEntry entry = new JournalEntry("Old title", "Old content");
        when(hashtagService.getOrCreate("work")).thenReturn(new Hashtag("Work"));
        when(repository.findById(7L)).thenReturn(Optional.of(entry));
        when(repository.save(entry)).thenReturn(entry);

        JournalEntryResponse updated = service.update(7L,
                new JournalEntryRequest(" New title ", " New content ", Set.of("work")));

        assertEquals("New title", updated.title());
        assertEquals("New content", updated.content());
        assertEquals(Set.of("Work"), updated.hashtags());
        verify(repository).save(entry);
    }

    @Test
    void updateThrowsNotFoundWhenEntryIsMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.update(7L, new JournalEntryRequest("Title", "Content", Set.of())));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void deleteRemovesExistingEntry() {
        when(repository.existsById(7L)).thenReturn(true);
        service.delete(7L);
        verify(repository).deleteById(7L);
    }

    @Test
    void deleteThrowsNotFoundWhenEntryIsMissing() {
        when(repository.existsById(7L)).thenReturn(false);
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.delete(7L));
        assertEquals(404, error.getStatusCode().value());
    }
}
