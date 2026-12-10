package com.example.journal.entry;

import java.time.Instant;
import java.util.Set;

public record JournalEntryResponse(
        Long id,
        String title,
        String content,
        Instant createdAt,
        Instant updatedAt,
        Set<String> hashtags
) {
}
