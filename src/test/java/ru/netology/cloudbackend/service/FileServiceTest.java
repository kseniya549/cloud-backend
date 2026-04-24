package ru.netology.cloudbackend.service;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.netology.cloudbackend.model.FileEntity;
import ru.netology.cloudbackend.model.User;
import ru.netology.cloudbackend.model.dto.FileInResponse;
import ru.netology.cloudbackend.repository.FileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private FileRepository fileRepository;

    @InjectMocks
    private FileService fileService;

    private User testUser;
    private Path mockStoragePath;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "test", "pass");
        mockStoragePath = Path.of("/mock/storage");
        // Инжектируем путь из конфига через рефлексию (т.к. @Value не работает в unit-тестах)
        ReflectionTestUtils.setField(fileService, "storagePath", mockStoragePath.toString());
    }

    @Test
    void listFiles_returnsAllWithoutLimit() {

        FileEntity f1 = new FileEntity(1L, "doc1.pdf", 1024L, testUser);
        FileEntity f2 = new FileEntity(2L, "doc2.pdf", 2048L, testUser);
        when(fileRepository.findByUser(testUser)).thenReturn(List.of(f1, f2));


        List<FileInResponse> result = fileService.listFiles(testUser, null);


        assertEquals(2, result.size());
        assertEquals("doc1.pdf", result.get(0).getFilename());
        assertEquals(1024L, result.get(0).getSize());
        verify(fileRepository).findByUser(testUser);
    }

    @Test
    void listFiles_respectsLimit() {

        when(fileRepository.findByUserLimit(testUser, 1))
                .thenReturn(List.of(new FileEntity(1L, "only.pdf", 500L, testUser)));


        List<FileInResponse> result = fileService.listFiles(testUser, 1);


        assertEquals(1, result.size());
        verify(fileRepository).findByUserLimit(testUser, 1);
    }

    @Test
    void deleteFile_removesFromDbAndDisk() throws IOException {

        String filename = "old.txt";
        Path userDir = mockStoragePath.resolve(testUser.getId().toString());
        Path filePath = userDir.resolve(filename);

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.exists(filePath)).thenReturn(true);


            fileService.deleteFile(testUser, filename);


            verify(fileRepository).deleteByUserAndFilename(testUser, filename);
            filesMock.verify(() -> Files.delete(filePath));
        }
    }

    @Test
    void renameFile_updatesNameAndMovesFile() throws IOException {

        String oldName = "old.txt";
        String newName = "new.txt";
        FileEntity entity = new FileEntity(1L, oldName, 300L, testUser);

        Path userDir = mockStoragePath.resolve(testUser.getId().toString());
        Path oldPath = userDir.resolve(oldName);
        Path newPath = userDir.resolve(newName);

        when(fileRepository.findByUserAndFilename(testUser, oldName))
                .thenReturn(Optional.of(entity));

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.exists(oldPath)).thenReturn(true);
            filesMock.when(() -> Files.exists(newPath)).thenReturn(false);


            fileService.renameFile(testUser, oldName, newName);


            assertEquals(newName, entity.getFilename());
            verify(fileRepository).save(entity);
            filesMock.verify(() -> Files.move(oldPath, newPath, StandardCopyOption.REPLACE_EXISTING));
        }
    }
}
