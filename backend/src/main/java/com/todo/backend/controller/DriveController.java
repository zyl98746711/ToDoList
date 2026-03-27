package com.todo.backend.controller;

import com.todo.backend.dto.CreateDriveFolderRequest;
import com.todo.backend.dto.DriveBrowseResponse;
import com.todo.backend.dto.DriveFileDTO;
import com.todo.backend.dto.DriveFolderDTO;
import com.todo.backend.entity.DriveFile;
import com.todo.backend.entity.DriveFolder;
import com.todo.backend.entity.User;
import com.todo.backend.repository.DriveFileRepository;
import com.todo.backend.repository.DriveFolderRepository;
import com.todo.backend.repository.UserRepository;
import com.todo.backend.service.DriveStorageService;
import com.todo.backend.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/drive")
public class DriveController {
    private final DriveFolderRepository driveFolderRepository;
    private final DriveFileRepository driveFileRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final DriveStorageService driveStorageService;

    public DriveController(
            DriveFolderRepository driveFolderRepository,
            DriveFileRepository driveFileRepository,
            UserRepository userRepository,
            JwtUtil jwtUtil,
            DriveStorageService driveStorageService
    ) {
        this.driveFolderRepository = driveFolderRepository;
        this.driveFileRepository = driveFileRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.driveStorageService = driveStorageService;
    }

    @GetMapping("/browse")
    public ResponseEntity<DriveBrowseResponse> browse(@RequestParam(required = false) Long parentId, HttpServletRequest request) {
        User user = getCurrentUser(request);
        DriveFolder parent = resolveFolder(parentId, user);

        DriveBrowseResponse response = new DriveBrowseResponse();
        response.setCurrentFolderId(parent != null ? parent.getId() : null);
        response.setBreadcrumbs(buildBreadcrumbs(parent));
        response.setFolders(driveFolderRepository.findByUserAndParentOrderByNameAsc(user, parent).stream().map(this::toFolderDTO).toList());
        response.setFiles(driveFileRepository.findByUserAndFolderOrderByCreatedAtDesc(user, parent).stream().map(this::toFileDTO).toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/folders")
    public ResponseEntity<DriveFolderDTO> createFolder(@Valid @RequestBody CreateDriveFolderRequest folderRequest, HttpServletRequest request) {
        User user = getCurrentUser(request);
        DriveFolder folder = new DriveFolder();
        folder.setUser(user);
        folder.setName(folderRequest.getName().trim());
        folder.setParent(resolveFolder(folderRequest.getParentId(), user));
        return ResponseEntity.status(HttpStatus.CREATED).body(toFolderDTO(driveFolderRepository.save(folder)));
    }

    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<DriveFileDTO>> uploadFiles(
            @RequestPart("files") MultipartFile[] files,
            @RequestParam(required = false) Long parentId,
            HttpServletRequest request
    ) throws IOException {
        User user = getCurrentUser(request);
        DriveFolder folder = resolveFolder(parentId, user);

        List<DriveFileDTO> saved = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                continue;
            }
            DriveFile driveFile = new DriveFile();
            driveFile.setUser(user);
            driveFile.setFolder(folder);
            driveFile.setName(StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "file");
            driveFile.setStoredName(driveStorageService.store(file));
            driveFile.setContentType(file.getContentType());
            driveFile.setSize(file.getSize());
            driveFile.setPublicToken(UUID.randomUUID().toString().replace("-", ""));
            saved.add(toFileDTO(driveFileRepository.save(driveFile)));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/public/{token}")
    public ResponseEntity<Resource> servePublic(@PathVariable String token) throws IOException {
        DriveFile file = driveFileRepository.findByPublicToken(token).orElseThrow(() -> new RuntimeException("File not found"));
        return buildFileResponse(file, false);
    }

    @GetMapping("/files/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, HttpServletRequest request) throws IOException {
        User user = getCurrentUser(request);
        DriveFile file = driveFileRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        if (!file.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return buildFileResponse(file, true);
    }

    @PutMapping("/files/{id}")
    public ResponseEntity<DriveFileDTO> renameFile(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        User user = getCurrentUser(request);
        DriveFile file = driveFileRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        if (!file.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String newName = body.get("name");
        if (StringUtils.hasText(newName)) {
            file.setName(newName.trim());
            driveFileRepository.save(file);
        }
        return ResponseEntity.ok(toFileDTO(file));
    }

    @DeleteMapping("/files/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id, HttpServletRequest request) {
        User user = getCurrentUser(request);
        DriveFile file = driveFileRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        if (!file.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            driveStorageService.delete(file);
        } catch (IOException e) {
            // Log error but continue to delete database record
        }
        driveFileRepository.delete(file);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/files/{id}/move")
    public ResponseEntity<DriveFileDTO> moveFile(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        User user = getCurrentUser(request);
        DriveFile file = driveFileRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        if (!file.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Object folderIdObj = body.get("folderId");
        DriveFolder targetFolder = null;
        if (folderIdObj != null) {
            Long folderId = folderIdObj instanceof Number ? ((Number) folderIdObj).longValue() : Long.parseLong(folderIdObj.toString());
            targetFolder = driveFolderRepository.findById(folderId).orElseThrow(() -> new RuntimeException("Folder not found"));
            if (!targetFolder.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        
        file.setFolder(targetFolder);
        return ResponseEntity.ok(toFileDTO(driveFileRepository.save(file)));
    }

    private ResponseEntity<Resource> buildFileResponse(DriveFile file, boolean attachment) throws IOException {
        Resource resource = new PathResource(driveStorageService.resolve(file));
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        String detected = file.getContentType();
        if (!StringUtils.hasText(detected) && resource.exists()) {
            detected = Files.probeContentType(resource.getFile().toPath());
        }
        if (StringUtils.hasText(detected)) {
            mediaType = MediaType.parseMediaType(detected);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentLength(file.getSize());
        headers.setContentDisposition((attachment ? ContentDisposition.attachment() : ContentDisposition.inline()).filename(file.getName()).build());
        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }

    private User getCurrentUser(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Unauthorized");
        }
        String token = authorizationHeader.substring(7);
        String email = jwtUtil.extractUsername(token);
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    private DriveFolder resolveFolder(Long folderId, User user) {
        if (folderId == null) return null;
        DriveFolder folder = driveFolderRepository.findById(folderId).orElseThrow(() -> new RuntimeException("Folder not found"));
        if (!folder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Forbidden folder");
        }
        return folder;
    }

    private List<DriveFolderDTO> buildBreadcrumbs(DriveFolder current) {
        List<DriveFolderDTO> crumbs = new ArrayList<>();
        DriveFolder root = new DriveFolder();
        root.setId(null);
        root.setName("全部文件");
        crumbs.add(toFolderDTO(root));

        List<DriveFolderDTO> stack = new ArrayList<>();
        DriveFolder cursor = current;
        while (cursor != null) {
            stack.add(0, toFolderDTO(cursor));
            cursor = cursor.getParent();
        }
        crumbs.addAll(stack);
        return crumbs;
    }

    private DriveFolderDTO toFolderDTO(DriveFolder folder) {
        DriveFolderDTO dto = new DriveFolderDTO();
        dto.setId(folder.getId());
        dto.setName(folder.getName());
        dto.setParentId(folder.getParent() != null ? folder.getParent().getId() : null);
        return dto;
    }

    private DriveFileDTO toFileDTO(DriveFile file) {
        DriveFileDTO dto = new DriveFileDTO();
        dto.setId(file.getId());
        dto.setName(file.getName());
        dto.setContentType(file.getContentType());
        dto.setSize(file.getSize());
        dto.setFolderId(file.getFolder() != null ? file.getFolder().getId() : null);
        dto.setPreviewUrl("/api/drive/public/" + file.getPublicToken());
        dto.setPublicUrl("/api/drive/public/" + file.getPublicToken());
        dto.setCreatedAt(file.getCreatedAt());
        return dto;
    }
}
