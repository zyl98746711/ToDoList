package com.todo.backend.dto;

import lombok.Data;

@Data
public class DriveFolderDTO {
    private Long id;
    private String name;
    private Long parentId;
}
