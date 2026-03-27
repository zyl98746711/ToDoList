package com.todo.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class UpdateTodoRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;
    
    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;
    
    private boolean completed;
    
    private Date dueDate;
    
    @NotBlank(message = "Collaboration mode is required")
    private String collaborationMode;
    
    private List<Long> collaboratorIds;
}