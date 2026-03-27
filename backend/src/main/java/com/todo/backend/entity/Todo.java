package com.todo.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "todos", indexes = {
    @Index(name = "idx_todos_due_date", columnList = "due_date"),
    @Index(name = "idx_todos_completed", columnList = "completed"),
    @Index(name = "idx_todos_collaboration_mode", columnList = "collaboration_mode")
})
@Data
public class Todo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column
    private String description;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "due_date")
    private Date dueDate;

    @Column(name = "collaboration_mode", nullable = false)
    private String collaborationMode; // ALL_COMPLETE, ANY_COMPLETE

    @OneToMany(mappedBy = "todo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TodoCollaboration> collaborations = new java.util.ArrayList<>();
}