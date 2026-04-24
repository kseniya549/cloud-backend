package ru.netology.cloudbackend.repository;


import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.netology.cloudbackend.model.FileEntity;
import ru.netology.cloudbackend.model.User;

import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    // 1. Получить все файлы пользователя
    List<FileEntity> findByUser(User user);

    // 2. Получить файлы с лимитом (используем Pageable)
    List<FileEntity> findByUser(User user, Pageable pageable);

    Optional<FileEntity> findByUserAndFilename(User user, String filename);

    // 3. Удалить файл по имени и пользователю
    void deleteByUserAndFilename(User user, String filename);
}