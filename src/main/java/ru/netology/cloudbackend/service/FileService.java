package ru.netology.cloudbackend.service;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudbackend.model.FileEntity;
import ru.netology.cloudbackend.model.User;
import ru.netology.cloudbackend.model.dto.FileInResponse;
import ru.netology.cloudbackend.repository.FileRepository;

import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;

    @Value("${app.file-storage-path}")
    private String storagePath;

    public List<FileInResponse> listFiles(User user, Integer limit) {
        List<FileEntity> files = limit != null
                ? fileRepository.findByUser(user, PageRequest.of(0, limit))
                : fileRepository.findByUser(user);

        return files.stream()
                .map(f -> new FileInResponse(f.getFilename(), f.getSize()))
                .collect(Collectors.toList());
    }

    public void uploadFile(User user, String filename, MultipartFile file) throws IOException {
        Path userDir = Paths.get(storagePath, user.getId().toString());
        Files.createDirectories(userDir);

        Path filePath = userDir.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        FileEntity fileEntity = new FileEntity();
        fileEntity.setFilename(filename);
        fileEntity.setSize(file.getSize());
        fileEntity.setUser(user);
        fileRepository.save(fileEntity);
    }

    public FileSystemResource downloadFile(User user, String filename) throws IOException {
        Path filePath = Paths.get(storagePath, user.getId().toString(), filename);
        if (!Files.exists(filePath)) throw new FileNotFoundException();
        return new FileSystemResource(filePath);
    }


    @Transactional
    public void deleteFile(User user, String filename) throws IOException {
        Path filePath = Paths.get(storagePath, user.getId().toString(), filename);
        Files.deleteIfExists(filePath);
        fileRepository.deleteByUserAndFilename(user, filename);
    }
    @Transactional
    public void renameFile(User user, String oldName, String newName) throws IOException {
        Path oldPath = Paths.get(storagePath, user.getId().toString(), oldName);
        Path newPath = Paths.get(storagePath, user.getId().toString(), newName);
        Files.move(oldPath, newPath, StandardCopyOption.REPLACE_EXISTING);

        FileEntity file = fileRepository.findByUserAndFilename(user, oldName)
                .orElseThrow();
        file.setFilename(newName);
        fileRepository.save(file);
    }
}
