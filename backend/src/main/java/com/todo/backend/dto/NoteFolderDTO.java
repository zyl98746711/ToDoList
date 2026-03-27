package com.todo.backend.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class NoteFolderDTO {
    private Long id;
    private String name;
    private Long parentId;
    private List<NoteFolderDTO> children = new ArrayList<>();
}
