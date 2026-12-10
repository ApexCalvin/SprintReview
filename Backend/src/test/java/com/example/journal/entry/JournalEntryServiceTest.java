package com.example.journal.entry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JournalEntryServiceTest {
    @Mock
    private JournalEntryRepository repository;

    @InjectMocks
    private JournalEntryService service;

    @Test
    void createTrimsAndSavesEntry() {
        when(repository.save(any(JournalEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));

        JournalEntry created = service.create(new JournalEntryRequest("  Title  ", "  Content  "));

        assertEquals("Title", created.getTitle());
        assertEquals("Content", created.getContent());
        verify(repository).save(any(JournalEntry.class));
    }

    @Test
    void findAllReturnsRepositoryEntries() {
        List<JournalEntry> entries = List.of(new JournalEntry("Title", "Content"));
        when(repository.findAll()).thenReturn(entries);

        assertEquals(entries, service.findAll());
    }

    @Test
    void findByIdReturnsEntryWhenPresent() {
        JournalEntry entry = new JournalEntry("Title", "Content");
        when(repository.findById(7L)).thenReturn(Optional.of(entry));

        assertEquals(entry, service.findById(7L));
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.findById(7L));

        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void updateChangesAndSavesEntry() {
        JournalEntry entry = new JournalEntry("Old title", "Old content");
        when(repository.findById(7L)).thenReturn(Optional.of(entry));
        when(repository.save(entry)).thenReturn(entry);

        JournalEntry updated = service.update(7L, new JournalEntryRequest(" New title ", " New content "));

        assertEquals("New title", updated.getTitle());
        assertEquals("New content", updated.getContent());
        verify(repository).save(entry);
    }

    @Test
    void updateThrowsNotFoundWhenEntryIsMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.update(7L, new JournalEntryRequest("Title", "Content")));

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
