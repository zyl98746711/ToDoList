package com.todo.backend.repository;

import com.todo.backend.entity.NoteFolder;
import com.todo.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteFolderRepository extends JpaRepository<NoteFolder, Long> {
    List<NoteFolder> findByUserOrderByNameAsc(User user);
}
