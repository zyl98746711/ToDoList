package com.todo.backend.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TodoDTO {
    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private Date dueDate;
    private String collaborationMode;
    private List<CollaborationDTO> collaborations;
}