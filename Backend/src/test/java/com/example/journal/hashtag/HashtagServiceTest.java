package com.example.journal.hashtag;

import com.example.journal.entry.JournalEntry;
import com.example.journal.entry.JournalEntryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HashtagServiceTest {
    @Mock private HashtagRepository hashtagRepository;
    @Mock private JournalEntryRepository journalEntryRepository;
    @InjectMocks private HashtagService service;

    @Test
    void createStripsHashAndCapitalizesName() {
        when(hashtagRepository.findByNameIgnoreCase("Travel")).thenReturn(Optional.empty());
        when(hashtagRepository.save(any(Hashtag.class))).thenAnswer(invocation -> invocation.getArgument(0));
        HashtagResponse created = service.create(new HashtagRequest(" #tRAVEL "));
        assertEquals("Travel", created.name());
        verify(hashtagRepository).save(any(Hashtag.class));
    }

    @Test
    void createRejectsDuplicateNameRegardlessOfCase() {
        when(hashtagRepository.findByNameIgnoreCase("Travel")).thenReturn(Optional.of(new Hashtag("Travel")));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(new HashtagRequest("travel")));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(hashtagRepository, never()).save(any(Hashtag.class));
    }

    @Test
    void createRejectsNamesContainingSpaces() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(new HashtagRequest("two words")));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void findAllReturnsHashtagsSortedByName() {
        when(hashtagRepository.findAll(any(Sort.class))).thenReturn(List.of(new Hashtag("Travel")));
        assertEquals("Travel", service.findAll().getFirst().name());
    }

    @Test
    void findByIdReturnsHashtag() {
        when(hashtagRepository.findById(3L)).thenReturn(Optional.of(new Hashtag("Travel")));
        assertEquals("Travel", service.findById(3L).name());
    }

    @Test
    void findByIdReturnsNotFoundForUnknownId() {
        when(hashtagRepository.findById(3L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.findById(3L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void updateRenamesHashtag() {
        Hashtag hashtag = new Hashtag("Travel");
        when(hashtagRepository.findById(3L)).thenReturn(Optional.of(hashtag));
        when(hashtagRepository.findByNameIgnoreCase("Outdoors")).thenReturn(Optional.empty());
        when(hashtagRepository.save(hashtag)).thenReturn(hashtag);
        HashtagResponse updated = service.update(3L, new HashtagRequest("outdoors"));
        assertEquals("Outdoors", updated.name());
        verify(hashtagRepository).save(hashtag);
    }

    @Test
    void updateRejectsAnotherHashtagsName() {
        when(hashtagRepository.findById(3L)).thenReturn(Optional.of(new Hashtag("Travel")));
        when(hashtagRepository.findByNameIgnoreCase("Work")).thenReturn(Optional.of(new Hashtag("Work")));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.update(3L, new HashtagRequest("work")));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void deleteUnlinksHashtagButPreservesEntry() {
        Hashtag hashtag = new Hashtag("Travel");
        JournalEntry entry = new JournalEntry("Trip", "Notes");
        entry.setHashtags(Set.of(hashtag));
        when(hashtagRepository.findById(3L)).thenReturn(Optional.of(hashtag));
        when(journalEntryRepository.findAllByHashtags_Id(3L)).thenReturn(List.of(entry));
        service.delete(3L);
        assertEquals(Set.of(), entry.getHashtags());
        verify(journalEntryRepository).save(entry);
        verify(hashtagRepository).delete(hashtag);
    }

    @Test
    void deleteReturnsNotFoundForUnknownId() {
        when(hashtagRepository.findById(3L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.delete(3L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(hashtagRepository, never()).delete(any(Hashtag.class));
    }

    @Test
    void getOrCreateReusesSavedName() {
        Hashtag existing = new Hashtag("Travel");
        when(hashtagRepository.findByNameIgnoreCase("Travel")).thenReturn(Optional.of(existing));
        assertEquals(existing, service.getOrCreate("#TRAVEL"));
        verify(hashtagRepository, never()).save(any(Hashtag.class));
    }

    @Test
    void getOrCreateSavesNewName() {
        when(hashtagRepository.findByNameIgnoreCase("Work")).thenReturn(Optional.empty());
        when(hashtagRepository.save(any(Hashtag.class))).thenAnswer(invocation -> invocation.getArgument(0));
        assertEquals("Work", service.getOrCreate("work").getName());
    }
}
