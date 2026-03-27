package com.todo.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "note_folders", indexes = {
    @Index(name = "idx_note_folders_user_id", columnList = "user_id"),
    @Index(name = "idx_note_folders_parent_id", columnList = "parent_id")
})
@Data
public class NoteFolder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private NoteFolder parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<NoteFolder> children = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = new Date();
    }
}
