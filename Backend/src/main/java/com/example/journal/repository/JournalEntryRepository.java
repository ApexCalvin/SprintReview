package com.example.journal.repository;

import com.example.journal.entity.JournalEntry;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
}
