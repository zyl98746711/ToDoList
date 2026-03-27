package com.todo.backend.repository;

import com.todo.backend.entity.DriveFolder;
import com.todo.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DriveFolderRepository extends JpaRepository<DriveFolder, Long> {
    List<DriveFolder> findByUserAndParentOrderByNameAsc(User user, DriveFolder parent);
}
