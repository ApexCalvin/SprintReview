package com.example.journal.entry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JournalEntryRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String content
) {
}
