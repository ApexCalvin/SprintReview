package com.example.journal.hashtag;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.UniqueConstraint;
import com.example.journal.account.Account;

@Entity
@Table(name = "hashtags", uniqueConstraints =
        @UniqueConstraint(name = "uq_hashtags_owner_name", columnNames = {"owner_id", "name"}))
public class Hashtag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    // Nullable while existing tags wait to be assigned to an account.
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Account owner;

    protected Hashtag() {
    }

    public Hashtag(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Account getOwner() { return owner; }

    public void setOwner(Account owner) { this.owner = owner; }

    public void rename(String name) {
        this.name = name;
    }
}
