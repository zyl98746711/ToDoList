package com.todo.backend.dto;

import lombok.Data;

@Data
public class CollaborationDTO {
    private Long userId;
    private String username;
    private boolean completed;
    private boolean isCreator;
}