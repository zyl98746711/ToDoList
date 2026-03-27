package com.todo.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "drive_files", indexes = {
    @Index(name = "idx_drive_files_user_id", columnList = "user_id"),
    @Index(name = "idx_drive_files_folder_id", columnList = "folder_id"),
    @Index(name = "idx_drive_files_public_token", columnList = "public_token")
})
@Data
public class DriveFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "folder_id")
    private DriveFolder folder;

    @Column(nullable = false)
    private String name;

    @Column(name = "stored_name", nullable = false)
    private String storedName;

    @Column(name = "content_type")
    private String contentType;

    @Column(nullable = false)
    private long size;

    @Column(name = "public_token", nullable = false, unique = true)
    private String publicToken;

    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = new Date();
    }
}
