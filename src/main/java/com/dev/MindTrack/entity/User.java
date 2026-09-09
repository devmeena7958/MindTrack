package com.dev.MindTrack.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "users")

public class User {



    @Id
    @GeneratedValue
    private UUID id;

    private String userName;
    private String password;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JsonManagedReference  // this will eliminate the infinite recursion problem when serializing the User object to JSON
    private List<JournalEntry> journalEntries = new ArrayList<>();


}
