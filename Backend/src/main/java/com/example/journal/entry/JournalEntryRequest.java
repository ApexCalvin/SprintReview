package com.example.journal.entry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record JournalEntryRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String content,
        Set<@NotBlank @Size(max = 50) String> hashtags
) {
}
