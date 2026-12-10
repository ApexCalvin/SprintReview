package com.example.journal.entry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JournalEntryController.class)
class JournalEntryControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private JournalEntryService service;

    @Test
    void createReturnsCreatedEntryAndHashtags() throws Exception {
        when(service.create(any(JournalEntryRequest.class))).thenReturn(
                new JournalEntryResponse(1L, "Title", "Content", null, null, Set.of("Travel")));
        mockMvc.perform(post("/api/entries").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"content\":\"Content\",\"hashtags\":[\"travel\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.hashtags[0]").value("Travel"));
        verify(service).create(any(JournalEntryRequest.class));
    }

    @Test
    void createRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/entries").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \",\"content\":\"Content\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllReturnsEntries() throws Exception {
        when(service.findAll()).thenReturn(List.of(new JournalEntryResponse(1L, "Title", "Content", null, null, Set.of())));
        mockMvc.perform(get("/api/entries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Title"));
    }

    @Test
    void findByIdReturnsEntry() throws Exception {
        when(service.findById(7L)).thenReturn(new JournalEntryResponse(7L, "Title", "Content", null, null, Set.of()));
        mockMvc.perform(get("/api/entries/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Content"));
    }

    @Test
    void updateReturnsUpdatedEntry() throws Exception {
        when(service.update(eq(7L), any(JournalEntryRequest.class))).thenReturn(
                new JournalEntryResponse(7L, "Updated", "Updated content", null, null, Set.of("Work")));
        mockMvc.perform(put("/api/entries/7").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated\",\"content\":\"Updated content\",\"hashtags\":[\"work\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.hashtags[0]").value("Work"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/entries/7")).andExpect(status().isNoContent());
        verify(service).delete(7L);
    }
}
