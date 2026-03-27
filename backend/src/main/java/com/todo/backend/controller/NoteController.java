package com.todo.backend.controller;

import com.todo.backend.dto.CreateNoteRequest;
import com.todo.backend.dto.NoteDTO;
import com.todo.backend.dto.UpdateNoteRequest;
import com.todo.backend.entity.Note;
import com.todo.backend.entity.NoteFolder;
import com.todo.backend.entity.User;
import com.todo.backend.repository.NoteFolderRepository;
import com.todo.backend.repository.NoteRepository;
import com.todo.backend.repository.UserRepository;
import com.todo.backend.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteRepository noteRepository;
    private final NoteFolderRepository noteFolderRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public NoteController(NoteRepository noteRepository, NoteFolderRepository noteFolderRepository, UserRepository userRepository, JwtUtil jwtUtil) {
        this.noteRepository = noteRepository;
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
    public ResponseEntity<List<NoteDTO>> getNotes(HttpServletRequest request) {
        User user = getCurrentUser(request);
        List<NoteDTO> notes = noteRepository.findByUserOrderByUpdatedAtDesc(user).stream()
                .map(this::toDTO)
                .toList();
        return ResponseEntity.ok(notes);
    }

    @PostMapping
    public ResponseEntity<NoteDTO> createNote(@Valid @RequestBody CreateNoteRequest noteRequest, HttpServletRequest request) {
        User user = getCurrentUser(request);
        Note note = new Note();
        note.setUser(user);
        note.setTitle(noteRequest.getTitle());
        note.setContent(noteRequest.getContent());
        note.setCategory(noteRequest.getCategory());
        note.setFolder(resolveFolder(noteRequest.getFolderId(), user));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(noteRepository.save(note)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDTO> updateNote(@PathVariable Long id, @Valid @RequestBody UpdateNoteRequest noteRequest, HttpServletRequest request) {
        User user = getCurrentUser(request);
        Note note = noteRepository.findById(id).orElseThrow(() -> new RuntimeException("Note not found"));
        if (!note.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        note.setTitle(noteRequest.getTitle());
        note.setContent(noteRequest.getContent());
        note.setCategory(noteRequest.getCategory());
        note.setFolder(resolveFolder(noteRequest.getFolderId(), user));
        return ResponseEntity.ok(toDTO(noteRepository.save(note)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id, HttpServletRequest request) {
        User user = getCurrentUser(request);
        Note note = noteRepository.findById(id).orElseThrow(() -> new RuntimeException("Note not found"));
        if (!note.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        noteRepository.delete(note);
        return ResponseEntity.noContent().build();
    }

    private NoteDTO toDTO(Note note) {
        NoteDTO dto = new NoteDTO();
        dto.setId(note.getId());
        dto.setTitle(note.getTitle());
        dto.setContent(note.getContent());
        dto.setCategory(note.getCategory());
        dto.setFolderId(note.getFolder() != null ? note.getFolder().getId() : null);
        dto.setFolderName(note.getFolder() != null ? note.getFolder().getName() : null);
        dto.setCreatedAt(note.getCreatedAt());
        dto.setUpdatedAt(note.getUpdatedAt());
        return dto;
    }

    private NoteFolder resolveFolder(Long folderId, User user) {
        if (folderId == null) {
            return null;
        }
        NoteFolder folder = noteFolderRepository.findById(folderId).orElseThrow(() -> new RuntimeException("Folder not found"));
        if (!folder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Forbidden folder");
        }
        return folder;
    }
}
