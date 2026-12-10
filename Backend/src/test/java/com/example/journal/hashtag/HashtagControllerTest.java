package com.example.journal.hashtag;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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

@WebMvcTest(HashtagController.class)
class HashtagControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private HashtagService service;

    @Test
    void createReturnsCreatedCapitalizedHashtag() throws Exception {
        when(service.create(any(HashtagRequest.class))).thenReturn(new HashtagResponse(1L, "Travel"));
        mockMvc.perform(post("/api/hashtags").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"travel\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Travel"));
    }

    @Test
    void createRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/hashtags").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDuplicateNameReturnsConflict() throws Exception {
        when(service.create(any(HashtagRequest.class))).thenThrow(
                new ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "duplicate"));
        mockMvc.perform(post("/api/hashtags").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"travel\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void findAllReturnsHashtags() throws Exception {
        when(service.findAll()).thenReturn(List.of(new HashtagResponse(1L, "Travel")));
        mockMvc.perform(get("/api/hashtags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Travel"));
    }

    @Test
    void findByIdReturnsHashtag() throws Exception {
        when(service.findById(1L)).thenReturn(new HashtagResponse(1L, "Travel"));
        mockMvc.perform(get("/api/hashtags/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Travel"));
    }

    @Test
    void updateReturnsRenamedHashtag() throws Exception {
        when(service.update(eq(1L), any(HashtagRequest.class))).thenReturn(new HashtagResponse(1L, "Outdoors"));
        mockMvc.perform(put("/api/hashtags/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"outdoors\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Outdoors"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/hashtags/1")).andExpect(status().isNoContent());
        verify(service).delete(1L);
    }
}
