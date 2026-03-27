package com.todo.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "todo_collaborations", indexes = {
    @Index(name = "idx_todo_collaborations_todo_id", columnList = "todo_id"),
    @Index(name = "idx_todo_collaborations_user_id", columnList = "user_id"),
    @Index(name = "idx_todo_collaborations_completed", columnList = "completed"),
    @Index(name = "idx_todo_collaborations_is_creator", columnList = "is_creator")
})
@Data
public class TodoCollaboration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "todo_id", nullable = false)
    private Todo todo;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "is_creator", nullable = false)
    private boolean isCreator;
}