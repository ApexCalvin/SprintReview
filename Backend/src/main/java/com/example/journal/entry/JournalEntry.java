package com.example.journal.entry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import com.example.journal.hashtag.Hashtag;
import com.example.journal.account.Account;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "journal_entries")
public class JournalEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    // Nullable while existing entries wait to be assigned to an account.
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Account owner;

    @ManyToMany
    @JoinTable(name = "journal_entry_hashtags",
            joinColumns = @JoinColumn(name = "journal_entry_id"),
            inverseJoinColumns = @JoinColumn(name = "hashtag_id"))
    private Set<Hashtag> hashtags = new HashSet<>();

    protected JournalEntry() {
    }

    public JournalEntry(String title, String content) {
        this.title = title;
        this.content = content;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Account getOwner() { return owner; }

    public void setOwner(Account owner) { this.owner = owner; }

    public Set<Hashtag> getHashtags() { return hashtags; }

    public void update(String title, String content, Set<Hashtag> hashtags) {
        this.title = title;
        this.content = content;
        this.hashtags.clear();
        this.hashtags.addAll(hashtags);
    }

    public void setHashtags(Set<Hashtag> hashtags) {
        this.hashtags.clear();
        this.hashtags.addAll(hashtags);
    }

    public void removeHashtag(Hashtag hashtag) {
        this.hashtags.remove(hashtag);
    }
}
