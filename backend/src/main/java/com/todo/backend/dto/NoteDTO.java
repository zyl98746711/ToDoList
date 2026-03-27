package com.todo.backend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class NoteDTO {
    private Long id;
    private String title;
    private String content;
    private String category;
    private Long folderId;
    private String folderName;
    private Date createdAt;
    private Date updatedAt;
}
