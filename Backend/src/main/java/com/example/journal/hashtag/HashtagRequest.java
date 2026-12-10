package com.example.journal.hashtag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HashtagRequest(
        @NotBlank @Size(max = 50) String name
) {
}
