package com.todo.backend.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DriveBrowseResponse {
    private Long currentFolderId;
    private List<DriveFolderDTO> breadcrumbs = new ArrayList<>();
    private List<DriveFolderDTO> folders = new ArrayList<>();
    private List<DriveFileDTO> files = new ArrayList<>();
}
