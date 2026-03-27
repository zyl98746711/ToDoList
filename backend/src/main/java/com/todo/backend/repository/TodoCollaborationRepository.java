package com.todo.backend.repository;

import com.todo.backend.entity.TodoCollaboration;
import com.todo.backend.entity.Todo;
import com.todo.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoCollaborationRepository extends JpaRepository<TodoCollaboration, Long> {
    List<TodoCollaboration> findByTodo(Todo todo);
    List<TodoCollaboration> findByUser(User user);
    TodoCollaboration findByTodoAndUser(Todo todo, User user);
}