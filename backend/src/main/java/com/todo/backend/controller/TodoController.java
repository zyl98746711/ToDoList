package com.todo.backend.controller;

import com.todo.backend.dto.CreateTodoRequest;
import com.todo.backend.dto.TodoDTO;
import com.todo.backend.dto.UpdateTodoRequest;
import com.todo.backend.entity.Todo;
import com.todo.backend.entity.TodoCollaboration;
import com.todo.backend.entity.User;
import com.todo.backend.repository.TodoCollaborationRepository;
import com.todo.backend.repository.TodoRepository;
import com.todo.backend.repository.UserRepository;
import com.todo.backend.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/todos")
public class TodoController {
    private final TodoRepository todoRepository;
    private final UserRepository userRepository;
    private final TodoCollaborationRepository collaborationRepository;
    private final JwtUtil jwtUtil;

    public TodoController(TodoRepository todoRepository, UserRepository userRepository, TodoCollaborationRepository collaborationRepository, JwtUtil jwtUtil) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
        this.collaborationRepository = collaborationRepository;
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

    @PostMapping
    public ResponseEntity<TodoDTO> createTodo(@Valid @RequestBody CreateTodoRequest request, HttpServletRequest httpRequest) {
        User user = getCurrentUser(httpRequest);
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(false);
        todo.setDueDate(request.getDueDate());
        todo.setCollaborationMode(request.getCollaborationMode() != null ? request.getCollaborationMode() : "ANY_COMPLETE");
        todoRepository.save(todo);

        // 添加创建者作为协作人员
        TodoCollaboration creatorCollaboration = new TodoCollaboration();
        creatorCollaboration.setTodo(todo);
        creatorCollaboration.setUser(user);
        creatorCollaboration.setCompleted(false);
        creatorCollaboration.setCreator(true);
        collaborationRepository.save(creatorCollaboration);

        // 添加其他协作人员
        if (request.getCollaboratorIds() != null) {
            for (Long collaboratorId : request.getCollaboratorIds()) {
                if (!collaboratorId.equals(user.getId())) {
                    User collaborator = userRepository.findById(collaboratorId).orElseThrow();
                    TodoCollaboration collaboration = new TodoCollaboration();
                    collaboration.setTodo(todo);
                    collaboration.setUser(collaborator);
                    collaboration.setCompleted(false);
                    collaboration.setCreator(false);
                    collaborationRepository.save(collaboration);
                }
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(todo));
    }

    @GetMapping
    public ResponseEntity<List<TodoDTO>> getTodos(HttpServletRequest httpRequest) {
        User user = getCurrentUser(httpRequest);
        List<TodoCollaboration> collaborations = collaborationRepository.findByUser(user);
        List<Todo> todos = collaborations.stream()
                .map(TodoCollaboration::getTodo)
                .distinct()
                .collect(Collectors.toList());
        List<TodoDTO> todoDTOs = todos.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(todoDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoDTO> getTodo(@PathVariable Long id, HttpServletRequest httpRequest) {
        User user = getCurrentUser(httpRequest);
        Todo todo = todoRepository.findById(id).orElseThrow();
        TodoCollaboration collaboration = collaborationRepository.findByTodoAndUser(todo, user);
        if (collaboration == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(convertToDTO(todo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoDTO> updateTodo(@PathVariable Long id, @Valid @RequestBody UpdateTodoRequest request, HttpServletRequest httpRequest) {
        User user = getCurrentUser(httpRequest);
        Todo todo = todoRepository.findById(id).orElseThrow();
        TodoCollaboration collaboration = collaborationRepository.findByTodoAndUser(todo, user);
        if (collaboration == null || !collaboration.isCreator()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(request.isCompleted());
        todo.setDueDate(request.getDueDate());
        todo.setCollaborationMode(request.getCollaborationMode() != null ? request.getCollaborationMode() : "ANY_COMPLETE");
        todoRepository.save(todo);

        // 更新协作人员
        if (request.getCollaboratorIds() != null) {
            // 删除现有的非创建者协作人员
            List<TodoCollaboration> existingCollaborations = collaborationRepository.findByTodo(todo);
            for (TodoCollaboration existingCollab : existingCollaborations) {
                if (!existingCollab.isCreator() && !request.getCollaboratorIds().contains(existingCollab.getUser().getId())) {
                    collaborationRepository.delete(existingCollab);
                }
            }

            // 添加新的协作人员
            for (Long collaboratorId : request.getCollaboratorIds()) {
                if (!collaboratorId.equals(user.getId())) {
                    User collaborator = userRepository.findById(collaboratorId).orElseThrow();
                    TodoCollaboration existingCollab = collaborationRepository.findByTodoAndUser(todo, collaborator);
                    if (existingCollab == null) {
                        TodoCollaboration newCollab = new TodoCollaboration();
                        newCollab.setTodo(todo);
                        newCollab.setUser(collaborator);
                        newCollab.setCompleted(false);
                        newCollab.setCreator(false);
                        collaborationRepository.save(newCollab);
                    }
                }
            }
        }

        return ResponseEntity.ok(convertToDTO(todo));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<TodoDTO> completeTodo(@PathVariable Long id, HttpServletRequest httpRequest) {
        User user = getCurrentUser(httpRequest);
        Todo todo = todoRepository.findById(id).orElseThrow();
        TodoCollaboration collaboration = collaborationRepository.findByTodoAndUser(todo, user);
        if (collaboration == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        collaboration.setCompleted(true);
        collaborationRepository.save(collaboration);

        // 检查是否需要更新待办事项状态
        updateTodoStatus(todo);

        return ResponseEntity.ok(convertToDTO(todo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id, HttpServletRequest httpRequest) {
        User user = getCurrentUser(httpRequest);
        Todo todo = todoRepository.findById(id).orElseThrow();
        TodoCollaboration collaboration = collaborationRepository.findByTodoAndUser(todo, user);
        if (collaboration == null || !collaboration.isCreator()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        todoRepository.delete(todo);
        return ResponseEntity.noContent().build();
    }

    private void updateTodoStatus(Todo todo) {
        List<TodoCollaboration> collaborations = collaborationRepository.findByTodo(todo);
        boolean allCompleted = collaborations.stream().allMatch(TodoCollaboration::isCompleted);
        boolean anyCompleted = collaborations.stream().anyMatch(TodoCollaboration::isCompleted);

        if (todo.getCollaborationMode().equals("ALL_COMPLETE")) {
            todo.setCompleted(allCompleted);
        } else if (todo.getCollaborationMode().equals("ANY_COMPLETE")) {
            todo.setCompleted(anyCompleted);
        }

        todoRepository.save(todo);
    }

    private TodoDTO convertToDTO(Todo todo) {
        TodoDTO dto = new TodoDTO();
        dto.setId(todo.getId());
        dto.setTitle(todo.getTitle());
        dto.setDescription(todo.getDescription());
        dto.setCompleted(todo.isCompleted());
        dto.setDueDate(todo.getDueDate());
        dto.setCollaborationMode(todo.getCollaborationMode());

        List<com.todo.backend.dto.CollaborationDTO> collaborationDTOs = todo.getCollaborations().stream().map(collab -> {
            com.todo.backend.dto.CollaborationDTO collabDTO = new com.todo.backend.dto.CollaborationDTO();
            collabDTO.setUserId(collab.getUser().getId());
            collabDTO.setUsername(collab.getUser().getUsername());
            collabDTO.setCompleted(collab.isCompleted());
            collabDTO.setCreator(collab.isCreator());
            return collabDTO;
        }).collect(Collectors.toList());

        dto.setCollaborations(collaborationDTOs);
        return dto;
    }
}