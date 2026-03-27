package com.todo.backend.controller;

import com.todo.backend.dto.CreateNoteFolderRequest;
import com.todo.backend.dto.NoteFolderDTO;
import com.todo.backend.entity.NoteFolder;
import com.todo.backend.entity.User;
import com.todo.backend.repository.NoteFolderRepository;
import com.todo.backend.repository.UserRepository;
import com.todo.backend.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/note-folders")
public class NoteFolderController {
    private final NoteFolderRepository noteFolderRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public NoteFolderController(NoteFolderRepository noteFolderRepository, UserRepository userRepository, JwtUtil jwtUtil) {
        this.noteFolderRepository = noteFolderRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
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

    @GetMapping
    public ResponseEntity<List<NoteFolderDTO>> getFolders(HttpServletRequest request) {
        User user = getCurrentUser(request);
        List<NoteFolder> folders = noteFolderRepository.findByUserOrderByNameAsc(user);
        return ResponseEntity.ok(toTree(folders));
    }

    @PostMapping
    public ResponseEntity<NoteFolderDTO> createFolder(@Valid @RequestBody CreateNoteFolderRequest folderRequest, HttpServletRequest request) {
        User user = getCurrentUser(request);
        NoteFolder folder = new NoteFolder();
        folder.setUser(user);
        folder.setName(folderRequest.getName());

        if (folderRequest.getParentId() != null) {
          NoteFolder parent = noteFolderRepository.findById(folderRequest.getParentId())
                  .orElseThrow(() -> new RuntimeException("Folder not found"));
          if (!parent.getUser().getId().equals(user.getId())) {
              return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
          }
          folder.setParent(parent);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(noteFolderRepository.save(folder)));
    }

    private List<NoteFolderDTO> toTree(List<NoteFolder> folders) {
        Map<Long, NoteFolderDTO> dtoMap = folders.stream()
                .map(this::toDTO)
                .collect(Collectors.toMap(NoteFolderDTO::getId, dto -> dto));

        List<NoteFolderDTO> roots = new ArrayList<>();
        for (NoteFolder folder : folders) {
            NoteFolderDTO dto = dtoMap.get(folder.getId());
            if (folder.getParent() != null && dtoMap.containsKey(folder.getParent().getId())) {
                dtoMap.get(folder.getParent().getId()).getChildren().add(dto);
            } else {
                roots.add(dto);
            }
        }
        return roots;
    }

    private NoteFolderDTO toDTO(NoteFolder folder) {
        NoteFolderDTO dto = new NoteFolderDTO();
        dto.setId(folder.getId());
        dto.setName(folder.getName());
        dto.setParentId(folder.getParent() != null ? folder.getParent().getId() : null);
        dto.setChildren(new ArrayList<>());
        return dto;
    }
}
