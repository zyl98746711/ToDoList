package com.todo.backend.repository;

import com.todo.backend.entity.DriveFile;
import com.todo.backend.entity.DriveFolder;
import com.todo.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriveFileRepository extends JpaRepository<DriveFile, Long> {
    List<DriveFile> findByUserAndFolderOrderByCreatedAtDesc(User user, DriveFolder folder);
    Optional<DriveFile> findByPublicToken(String publicToken);
}
