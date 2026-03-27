package com.todo.backend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class DriveFileDTO {
    private Long id;
    private String name;
    private String contentType;
    private long size;
    private Long folderId;
    private String previewUrl;
    private String publicUrl;
    private Date createdAt;
}
