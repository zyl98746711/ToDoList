package com.todo.backend.repository;

import com.todo.backend.entity.Note;
import com.todo.backend.entity.NoteFolder;
import com.todo.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByUserOrderByUpdatedAtDesc(User user);
    long countByFolder(NoteFolder folder);
}
